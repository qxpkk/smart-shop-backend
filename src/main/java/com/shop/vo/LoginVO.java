package com.shop.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录成功后的响应数据。
 */
@Data
@AllArgsConstructor
public class LoginVO {

    /** 后续请求使用的 JWT。 */
    private String token;

    /** 登录用户的基本信息。 */
    private UserVO user;
}
