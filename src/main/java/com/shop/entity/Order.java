package com.shop.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商城订单实体，对应数据库 shop_order 表。
 */
@Data
public class Order {

    /** 订单主键。 */
    private Long id;

    /** 对外展示且唯一的订单号。 */
    private String orderNo;

    /** 下单用户 ID。 */
    private Long userId;

    /** 优惠前商品金额。 */
    private BigDecimal originalAmount;

    /** 优惠券抵扣金额。 */
    private BigDecimal discountAmount;

    /** 实际应付金额。 */
    private BigDecimal totalAmount;

    /** 使用的用户优惠券记录 ID，可为空。 */
    private Long userCouponId;

    /** 订单状态：待发货、已发货、已完成、已取消。 */
    private String status;

    /** 收货人姓名。 */
    private String receiverName;

    /** 收货人手机号。 */
    private String receiverPhone;

    /** 收货地址。 */
    private String receiverAddress;

    /** 买家备注。 */
    private String remark;

    /** 下单时间。 */
    private LocalDateTime createTime;

    /** 最后更新时间。 */
    private LocalDateTime updateTime;
}
