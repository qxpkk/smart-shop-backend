package com.shop.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 对外返回的用户信息，不包含密码字段。
 */
@Data
public class UserVO {

    /** 用户主键。 */
    private Long id;

    /** 登录用户名。 */
    private String username;

    /** 展示昵称。 */
    private String nickname;

    /** 用户角色。 */
    private String role;

    /** 注册时间。 */
    private LocalDateTime createTime;
}
