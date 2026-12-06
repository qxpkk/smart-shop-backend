package com.shop.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CouponReceiveMessage implements Serializable {
    private Long userId;
    private Long couponId;
    private LocalDateTime receiveTime;
}
