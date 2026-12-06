package com.shop.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户注册请求参数。
 */
@Data
public class RegisterRequest {

    /** 登录用户名，注册后不可重复。 */
    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 30, message = "用户名长度应为 3-30 个字符")
    private String username;

    /** 明文密码，仅在服务端加密前短暂使用。 */
    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 50, message = "密码长度应为 6-50 个字符")
    private String password;

    /** 可选昵称，不填写时默认使用用户名。 */
    @Size(max = 30, message = "昵称最多 30 个字符")
    private String nickname;
}
