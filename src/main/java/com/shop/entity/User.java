package com.shop.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户实体，对应数据库 user 表。
 */
@Data
public class User {

    /** 用户主键。 */
    private Long id;

    /** 登录用户名，全局唯一。 */
    private String username;

    /** BCrypt 加密后的密码，不向前端返回。 */
    private String password;

    /** 页面展示昵称。 */
    private String nickname;

    /** 用户角色，例如 USER、ADMIN。 */
    private String role;

    /** 账号创建时间。 */
    private LocalDateTime createTime;
}
