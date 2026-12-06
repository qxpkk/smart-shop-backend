package com.shop.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 用户登录请求参数。
 */
@Data
public class LoginRequest {

    /** 登录用户名。 */
    @NotBlank(message = "用户名不能为空")
    private String username;

    /** 登录密码，服务端会与 BCrypt 密文比对。 */
    @NotBlank(message = "密码不能为空")
    private String password;
}
