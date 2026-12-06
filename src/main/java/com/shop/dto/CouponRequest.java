package com.shop.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 新增或修改优惠券时使用的请求参数。
 */
@Data
public class CouponRequest {

    /** 优惠券展示名称。 */
    @NotBlank(message = "优惠券名称不能为空")
    @Size(max = 100, message = "优惠券名称最多 100 个字符")
    private String name;

    /** 优惠类型，仅支持满减或折扣。 */
    @NotBlank(message = "优惠券类型不能为空")
    @Pattern(regexp = "满减|折扣", message = "优惠券类型只能为满减或折扣")
    private String type;

    /** 使用优惠券所需的最低消费金额。 */
    @NotNull(message = "使用门槛不能为空")
    @DecimalMin(value = "0.00", message = "使用门槛不能小于 0")
    private BigDecimal threshold;

    /** 满减金额或折扣数值。 */
    @NotNull(message = "优惠额度不能为空")
    @DecimalMin(value = "0.01", message = "优惠额度必须大于 0")
    private BigDecimal discount;

    /** 优惠券可领取的开始时间。 */
    @NotNull(message = "开始时间不能为空")
    private LocalDateTime startTime;

    /** 优惠券可领取的结束时间。 */
    @NotNull(message = "结束时间不能为空")
    private LocalDateTime endTime;

    /** 可发放库存。 */
    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能小于 0")
    private Integer stock;

    /** 启用状态：1 启用，0 停用。 */
    @NotNull(message = "状态不能为空")
    @Min(0)
    @Max(1)
    private Integer status;
}
