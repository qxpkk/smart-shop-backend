package com.shop.service;

import com.shop.dto.OrderCreateRequest;
import com.shop.vo.OrderVO;
import com.shop.vo.PageResult;

/**
 * 订单业务服务。
 */
public interface OrderService {

    /** 创建订单并完成库存扣减和优惠券核销。 */
    OrderVO create(Long userId, OrderCreateRequest request);

    /** 分页查询当前用户订单。 */
    PageResult<OrderVO> pageForUser(Long userId, int page, int size, String status);

    /** 查询当前用户订单详情。 */
    OrderVO detailForUser(Long userId, Long orderId);

    /** 取消当前用户尚未发货的订单。 */
    void cancel(Long userId, Long orderId);

    /** 管理员分页查询全部订单。 */
    PageResult<OrderVO> pageAll(int page, int size, String status);

    /** 管理员推进订单状态。 */
    void updateStatus(Long orderId, String status);
}
