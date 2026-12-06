package com.shop.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户领券记录，对应数据库 user_coupon 表。
 */
@Data
public class UserCoupon {

    /** 领取记录主键。 */
    private Long id;

    /** 领取用户 ID。 */
    private Long userId;

    /** 优惠券 ID。 */
    private Long couponId;

    /** 使用状态：未使用、已使用、已过期。 */
    private String status;

    /** 领取时间。 */
    private LocalDateTime receiveTime;

    /** 实际使用时间，未使用时为空。 */
    private LocalDateTime useTime;
}
