package com.shop.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 我的优惠券列表项，由领券记录和优惠券信息组合而成。
 */
@Data
public class MineCouponVO {

    /** 用户领券记录 ID。 */
    private Long id;

    /** 原始优惠券 ID。 */
    private Long couponId;

    /** 优惠券名称。 */
    private String name;

    /** 优惠类型。 */
    private String type;

    /** 使用门槛。 */
    private BigDecimal threshold;

    /** 优惠额度。 */
    private BigDecimal discount;

    /** 生效开始时间。 */
    private LocalDateTime startTime;

    /** 生效结束时间。 */
    private LocalDateTime endTime;

    /** 用户侧使用状态。 */
    private String status;

    /** 领取时间。 */
    private LocalDateTime receiveTime;

    /** 使用时间。 */
    private LocalDateTime useTime;
}
