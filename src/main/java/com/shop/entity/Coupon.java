package com.shop.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 优惠券实体，对应数据库 coupon 表。
 */
@Data
public class Coupon {

    /** 优惠券主键。 */
    private Long id;

    /** 优惠券名称。 */
    private String name;

    /** 优惠类型：满减或折扣。 */
    private String type;

    /** 使用门槛金额。 */
    private BigDecimal threshold;

    /** 满减金额或折扣值。 */
    private BigDecimal discount;

    /** 可领取开始时间。 */
    private LocalDateTime startTime;

    /** 可领取截止时间。 */
    private LocalDateTime endTime;

    /** 可发放库存。 */
    private Integer stock;

    /** 启用状态：1 启用，0 停用。 */
    private Integer status;

    /** 创建时间。 */
    private LocalDateTime createTime;
}
