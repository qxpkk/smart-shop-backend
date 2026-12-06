package com.shop.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单列表和详情共用的响应结构。
 */
@Data
public class OrderVO {

    /** 订单主键。 */
    private Long id;

    /** 唯一订单号。 */
    private String orderNo;

    /** 下单用户 ID。 */
    private Long userId;

    /** 下单用户名，供管理员订单列表展示。 */
    private String username;

    /** 下单用户昵称，供管理员订单列表展示。 */
    private String nickname;

    /** 优惠前金额。 */
    private BigDecimal originalAmount;

    /** 优惠抵扣金额。 */
    private BigDecimal discountAmount;

    /** 实际应付金额。 */
    private BigDecimal totalAmount;

    /** 使用的用户优惠券记录 ID。 */
    private Long userCouponId;

    /** 当前订单状态。 */
    private String status;

    /** 收货人。 */
    private String receiverName;

    /** 收货手机号。 */
    private String receiverPhone;

    /** 收货地址。 */
    private String receiverAddress;

    /** 买家备注。 */
    private String remark;

    /** 下单时间。 */
    private LocalDateTime createTime;

    /** 更新时间。 */
    private LocalDateTime updateTime;

    /** 订单明细。 */
    private List<OrderItemVO> items;
}
