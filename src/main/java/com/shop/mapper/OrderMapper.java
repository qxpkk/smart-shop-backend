package com.shop.mapper;

import com.shop.entity.Order;
import com.shop.entity.OrderItem;
import com.shop.vo.OrderItemVO;
import com.shop.vo.OrderVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 订单与订单明细数据访问接口。
 */
public interface OrderMapper {

    /** 新增订单并回填主键。 */
    int insert(Order order);

    /** 新增订单明细。 */
    int insertItem(OrderItem orderItem);

    /** 统计当前用户订单数量。 */
    long countByUser(@Param("userId") Long userId, @Param("status") String status);

    /** 分页查询当前用户订单。 */
    List<OrderVO> selectByUser(@Param("userId") Long userId,
                               @Param("status") String status,
                               @Param("offset") int offset,
                               @Param("size") int size);

    /** 查询当前用户的指定订单。 */
    OrderVO findByIdAndUser(@Param("id") Long id, @Param("userId") Long userId);

    /** 管理员统计全部订单数量。 */
    long countAll(@Param("status") String status);

    /** 管理员分页查询全部订单。 */
    List<OrderVO> selectAll(@Param("status") String status,
                            @Param("offset") int offset,
                            @Param("size") int size);

    /** 按订单 ID 查询订单，供管理员更新状态。 */
    Order findEntityById(@Param("id") Long id);

    /** 查询指定订单的明细列表。 */
    List<OrderItemVO> selectItems(@Param("orderId") Long orderId);

    /** 仅在订单仍为待发货时标记取消，防止与管理员发货并发冲突。 */
    int markCancelled(@Param("id") Long id, @Param("userId") Long userId);

    /** 仅在订单处于预期原状态时推进状态，防止重复或越级流转。 */
    int updateStatusIfCurrent(@Param("id") Long id,
                              @Param("currentStatus") String currentStatus,
                              @Param("targetStatus") String targetStatus);
}
