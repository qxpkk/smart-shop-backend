package com.shop.service.impl;

import com.shop.common.BusinessException;
import com.shop.dto.OrderCreateRequest;
import com.shop.entity.Order;
import com.shop.entity.OrderItem;
import com.shop.entity.Product;
import com.shop.mapper.OrderMapper;
import com.shop.mapper.ProductMapper;
import com.shop.mapper.UserCouponMapper;
import com.shop.service.OrderService;
import com.shop.vo.MineCouponVO;
import com.shop.vo.OrderItemVO;
import com.shop.vo.OrderVO;
import com.shop.vo.PageResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * 订单业务实现，负责价格计算、库存、优惠券和订单状态的一致性。
 */
@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private static final String STATUS_PENDING = "待发货";
    private static final String STATUS_SHIPPED = "已发货";
    private static final String STATUS_COMPLETED = "已完成";
    private static final BigDecimal TEN = new BigDecimal("10");
    private static final DateTimeFormatter ORDER_TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final UserCouponMapper userCouponMapper;

    /** 创建订单；任一库存、订单或优惠券更新失败都会整体回滚。 */
    @Override
    @Transactional
    public OrderVO create(Long userId, OrderCreateRequest request) {
        Product product = productMapper.findById(request.getProductId());
        if (product == null || product.getStatus() == null || product.getStatus() != 1) {
            throw new BusinessException("商品不存在或已下架");
        }
        if (product.getStock() == null || product.getStock() < request.getQuantity()) {
            throw new BusinessException("商品库存不足");
        }

        // 原子扣减库存，防止多个用户同时购买时超卖。
        if (productMapper.decrementStock(product.getId(), request.getQuantity()) == 0) {
            throw new BusinessException("商品库存不足或已下架");
        }

        BigDecimal originalAmount = product.getPrice()
                .multiply(BigDecimal.valueOf(request.getQuantity()))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal discountAmount = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        if (request.getUserCouponId() != null) {
            MineCouponVO userCoupon = userCouponMapper.findMineById(
                    userId, request.getUserCouponId());
            discountAmount = calculateCouponDiscount(userCoupon, originalAmount);
        }

        BigDecimal totalAmount = originalAmount.subtract(discountAmount)
                .max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setOriginalAmount(originalAmount);
        order.setDiscountAmount(discountAmount);
        order.setTotalAmount(totalAmount);
        order.setUserCouponId(request.getUserCouponId());
        order.setStatus(STATUS_PENDING);
        order.setReceiverName(request.getReceiverName().trim());
        order.setReceiverPhone(request.getReceiverPhone().trim());
        order.setReceiverAddress(request.getReceiverAddress().trim());
        order.setRemark(StringUtils.hasText(request.getRemark()) ? request.getRemark().trim() : null);
        orderMapper.insert(order);

        OrderItem item = new OrderItem();
        item.setOrderId(order.getId());
        item.setProductId(product.getId());
        item.setProductName(product.getName());
        item.setProductImage(product.getImageUrl());
        item.setProductPrice(product.getPrice());
        item.setQuantity(request.getQuantity());
        item.setSubtotal(originalAmount);
        orderMapper.insertItem(item);

        if (request.getUserCouponId() != null
                && userCouponMapper.markUsed(userId, request.getUserCouponId()) == 0) {
            throw new BusinessException("优惠券已被使用，请重新选择");
        }

        return detailForUser(userId, order.getId());
    }

    @Override
    public PageResult<OrderVO> pageForUser(Long userId, int page, int size, String status) {
        int offset = (page - 1) * size;
        long total = orderMapper.countByUser(userId, status);
        List<OrderVO> orders = orderMapper.selectByUser(userId, status, offset, size);
        fillItems(orders);
        return PageResult.of(total, orders);
    }

    @Override
    public OrderVO detailForUser(Long userId, Long orderId) {
        OrderVO order = orderMapper.findByIdAndUser(orderId, userId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        order.setItems(orderMapper.selectItems(orderId));
        return order;
    }

    /** 仅待发货订单允许取消，并恢复库存及优惠券状态。 */
    @Override
    @Transactional
    public void cancel(Long userId, Long orderId) {
        OrderVO order = detailForUser(userId, orderId);
        if (!STATUS_PENDING.equals(order.getStatus())) {
            throw new BusinessException("当前订单状态不允许取消");
        }

        // 先原子占用取消操作，防止管理员同时发货导致库存重复恢复。
        if (orderMapper.markCancelled(orderId, userId) == 0) {
            throw new BusinessException("订单状态已变化，请刷新后重试");
        }
        for (OrderItemVO item : order.getItems()) {
            if (item.getProductId() != null) {
                productMapper.increaseStock(item.getProductId(), item.getQuantity());
            }
        }
        if (order.getUserCouponId() != null) {
            userCouponMapper.restore(userId, order.getUserCouponId());
        }
    }

    @Override
    public PageResult<OrderVO> pageAll(int page, int size, String status) {
        int offset = (page - 1) * size;
        long total = orderMapper.countAll(status);
        List<OrderVO> orders = orderMapper.selectAll(status, offset, size);
        fillItems(orders);
        return PageResult.of(total, orders);
    }

    /** 状态只能按待发货、已发货、已完成的顺序推进。 */
    @Override
    @Transactional
    public void updateStatus(Long orderId, String status) {
        Order order = orderMapper.findEntityById(orderId);
        if (order == null) {
            throw new BusinessException(404, "订单不存在");
        }
        boolean validTransition =
                (STATUS_PENDING.equals(order.getStatus()) && STATUS_SHIPPED.equals(status))
                        || (STATUS_SHIPPED.equals(order.getStatus()) && STATUS_COMPLETED.equals(status));
        if (!validTransition) {
            throw new BusinessException("订单状态流转不合法");
        }
        if (orderMapper.updateStatusIfCurrent(orderId, order.getStatus(), status) == 0) {
            throw new BusinessException("订单状态已变化，请刷新后重试");
        }
    }

    /**
     * 校验优惠券归属、状态、有效期和使用门槛，并计算实际抵扣金额。
     */
    private BigDecimal calculateCouponDiscount(MineCouponVO coupon, BigDecimal originalAmount) {
        if (coupon == null) {
            throw new BusinessException("优惠券不存在或不属于当前用户");
        }
        if (!"未使用".equals(coupon.getStatus())) {
            throw new BusinessException("优惠券不可用");
        }
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(coupon.getStartTime()) || now.isAfter(coupon.getEndTime())) {
            throw new BusinessException("优惠券不在有效期内");
        }
        if (originalAmount.compareTo(coupon.getThreshold()) < 0) {
            throw new BusinessException("订单金额未达到优惠券使用门槛");
        }

        BigDecimal discount;
        if ("折扣".equals(coupon.getType())) {
            BigDecimal rate = BigDecimal.ONE.subtract(
                    coupon.getDiscount().divide(TEN, 4, RoundingMode.HALF_UP));
            discount = originalAmount.multiply(rate);
        } else {
            discount = coupon.getDiscount();
        }
        return discount.min(originalAmount).max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
    }

    /** 批量补全订单明细，让列表页可以直接展示购买商品。 */
    private void fillItems(List<OrderVO> orders) {
        for (OrderVO order : orders) {
            order.setItems(orderMapper.selectItems(order.getId()));
        }
    }

    /** 使用时间戳和随机数生成便于展示的订单号。 */
    private String generateOrderNo() {
        return "QH"
                + LocalDateTime.now().format(ORDER_TIME_FORMAT)
                + String.format("%06d", ThreadLocalRandom.current().nextInt(1_000_000));
    }
}
