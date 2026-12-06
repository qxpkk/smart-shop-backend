package com.shop.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码统一使用 BCrypt，不在数据库保存明文。
 */
@Configuration
public class PasswordConfig {

    /** 注册 BCrypt 编码器，确保全项目使用同一密码加密策略。 */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
