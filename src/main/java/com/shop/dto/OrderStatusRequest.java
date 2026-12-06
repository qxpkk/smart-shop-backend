package com.shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 管理员更新订单状态请求。
 */
@Data
public class OrderStatusRequest {

    /** 仅允许管理员将待发货订单标记为已发货，或将已发货订单标记为已完成。 */
    @NotBlank(message = "订单状态不能为空")
    @Pattern(regexp = "已发货|已完成", message = "仅支持更新为已发货或已完成")
    private String status;
}
