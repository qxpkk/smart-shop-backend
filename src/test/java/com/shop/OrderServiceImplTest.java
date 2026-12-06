package com.shop;

import com.shop.dto.OrderCreateRequest;
import com.shop.entity.Order;
import com.shop.entity.OrderItem;
import com.shop.entity.Product;
import com.shop.mapper.OrderMapper;
import com.shop.mapper.ProductMapper;
import com.shop.mapper.UserCouponMapper;
import com.shop.service.impl.OrderServiceImpl;
import com.shop.vo.MineCouponVO;
import com.shop.vo.OrderItemVO;
import com.shop.vo.OrderVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * 订单核心事务逻辑单元测试。
 */
@ExtendWith(MockitoExtension.class)
class OrderServiceImplTest {

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private ProductMapper productMapper;

    @Mock
    private UserCouponMapper userCouponMapper;

    @InjectMocks
    private OrderServiceImpl orderService;

    /** 未使用优惠券时应按商品单价乘数量计算订单金额。 */
    @Test
    void shouldCreateOrderAndCalculateAmount() {
        Product product = product(1L, "测试商品", "100.00", 10);
        when(productMapper.findById(1L)).thenReturn(product);
        when(productMapper.decrementStock(1L, 2)).thenReturn(1);
        when(orderMapper.insert(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(10L);
            return 1;
        });
        when(orderMapper.findByIdAndUser(10L, 2L)).thenReturn(orderView(10L));
        when(orderMapper.selectItems(10L)).thenReturn(List.of());

        OrderCreateRequest request = request(2, null);
        orderService.create(2L, request);

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderMapper).insert(orderCaptor.capture());
        assertEquals(new BigDecimal("200.00"), orderCaptor.getValue().getOriginalAmount());
        assertEquals(new BigDecimal("200.00"), orderCaptor.getValue().getTotalAmount());

        ArgumentCaptor<OrderItem> itemCaptor = ArgumentCaptor.forClass(OrderItem.class);
        verify(orderMapper).insertItem(itemCaptor.capture());
        assertEquals(2, itemCaptor.getValue().getQuantity());
    }

    /** 满减券达到门槛后应抵扣对应金额并完成核销。 */
    @Test
    void shouldApplyCouponDiscount() {
        Product product = product(1L, "测试商品", "100.00", 10);
        MineCouponVO coupon = new MineCouponVO();
        coupon.setId(7L);
        coupon.setType("满减");
        coupon.setThreshold(new BigDecimal("100.00"));
        coupon.setDiscount(new BigDecimal("20.00"));
        coupon.setStatus("未使用");
        coupon.setStartTime(LocalDateTime.now().minusDays(1));
        coupon.setEndTime(LocalDateTime.now().plusDays(1));

        when(productMapper.findById(1L)).thenReturn(product);
        when(productMapper.decrementStock(1L, 2)).thenReturn(1);
        when(userCouponMapper.findMineById(2L, 7L)).thenReturn(coupon);
        when(userCouponMapper.markUsed(2L, 7L)).thenReturn(1);
        when(orderMapper.insert(any(Order.class))).thenAnswer(invocation -> {
            Order order = invocation.getArgument(0);
            order.setId(11L);
            return 1;
        });
        when(orderMapper.findByIdAndUser(11L, 2L)).thenReturn(orderView(11L));
        when(orderMapper.selectItems(11L)).thenReturn(List.of());

        orderService.create(2L, request(2, 7L));

        ArgumentCaptor<Order> orderCaptor = ArgumentCaptor.forClass(Order.class);
        verify(orderMapper).insert(orderCaptor.capture());
        assertEquals(new BigDecimal("20.00"), orderCaptor.getValue().getDiscountAmount());
        assertEquals(new BigDecimal("180.00"), orderCaptor.getValue().getTotalAmount());
        verify(userCouponMapper).markUsed(2L, 7L);
    }

    /** 取消待发货订单应归还库存、恢复优惠券并更新订单状态。 */
    @Test
    void shouldRestoreStockAndCouponWhenCancelled() {
        OrderVO order = orderView(12L);
        order.setUserCouponId(7L);
        OrderItemVO item = new OrderItemVO();
        item.setProductId(1L);
        item.setQuantity(3);
        order.setItems(List.of(item));
        when(orderMapper.findByIdAndUser(12L, 2L)).thenReturn(order);
        when(orderMapper.selectItems(12L)).thenReturn(List.of(item));
        when(orderMapper.markCancelled(12L, 2L)).thenReturn(1);

        orderService.cancel(2L, 12L);

        verify(productMapper).increaseStock(1L, 3);
        verify(userCouponMapper).restore(2L, 7L);
        verify(orderMapper).markCancelled(12L, 2L);
    }

    private Product product(Long id, String name, String price, int stock) {
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setImageUrl("https://example.com/product.jpg");
        product.setPrice(new BigDecimal(price));
        product.setStock(stock);
        product.setStatus(1);
        return product;
    }

    private OrderCreateRequest request(int quantity, Long userCouponId) {
        OrderCreateRequest request = new OrderCreateRequest();
        request.setProductId(1L);
        request.setQuantity(quantity);
        request.setReceiverName("测试用户");
        request.setReceiverPhone("13800138000");
        request.setReceiverAddress("测试地址");
        request.setUserCouponId(userCouponId);
        return request;
    }

    private OrderVO orderView(Long id) {
        OrderVO order = new OrderVO();
        order.setId(id);
        order.setStatus("待发货");
        return order;
    }
}
