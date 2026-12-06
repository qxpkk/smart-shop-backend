package com.shop.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建订单请求参数。
 */
@Data
public class OrderCreateRequest {

    /** 要购买的商品 ID。 */
    @NotNull(message = "商品不能为空")
    @Min(value = 1, message = "商品 ID 不合法")
    private Long productId;

    /** 购买数量，单次最多 99 件。 */
    @NotNull(message = "购买数量不能为空")
    @Min(value = 1, message = "购买数量至少为 1")
    @Max(value = 99, message = "单次最多购买 99 件")
    private Integer quantity;

    /** 收货人姓名。 */
    @NotBlank(message = "收货人不能为空")
    @Size(max = 30, message = "收货人姓名最多 30 个字符")
    private String receiverName;

    /** 中国大陆手机号。 */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的手机号")
    private String receiverPhone;

    /** 详细收货地址。 */
    @NotBlank(message = "收货地址不能为空")
    @Size(max = 255, message = "收货地址最多 255 个字符")
    private String receiverAddress;

    /** 可选的用户优惠券记录 ID。 */
    private Long userCouponId;

    /** 可选的订单备注。 */
    @Size(max = 200, message = "订单备注最多 200 个字符")
    private String remark;
}
