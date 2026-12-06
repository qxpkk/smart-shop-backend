package com.shop.dto;

import com.shop.entity.UserAddress;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 新增或修改收货地址的请求参数。
 */
@Data
public class UserAddressRequest {

    @NotBlank(message = "收货人不能为空")
    @Size(max = 50, message = "收货人姓名最多 50 个字符")
    private String receiverName;

    @NotBlank(message = "电话不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "请输入正确的手机号")
    private String receiverPhone;

    @NotBlank(message = "地址不能为空")
    @Size(max = 255, message = "收货地址最多 255 个字符")
    private String receiverAddress;

    /** 标签，如 家/公司，可为空 */
    @Size(max = 20, message = "地址标签最多 20 个字符")
    private String tag;

    /** 是否设为默认，0/1，可为空（空按 0 处理） */
    @Min(value = 0, message = "默认地址标记只能为 0 或 1")
    @Max(value = 1, message = "默认地址标记只能为 0 或 1")
    private Integer isDefault;

    /** 转实体，userId 由 Service 从 UserContext 注入，前端不传 */
    public UserAddress toEntity() {
        UserAddress a = new UserAddress();
        a.setReceiverName(receiverName);
        a.setReceiverPhone(receiverPhone);
        a.setReceiverAddress(receiverAddress);
        a.setTag(tag);
        a.setIsDefault(isDefault == null ? 0 : isDefault);
        return a;
    }
}
