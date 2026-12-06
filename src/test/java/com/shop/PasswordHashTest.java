package com.shop;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证初始化 SQL 中的演示密码确实可以使用 BCrypt 匹配。
 */
class PasswordHashTest {

    /** 确保文档中的演示账号密码 123456 与种子密文一致。 */
    @Test
    void seedPasswordShouldBeBcryptEncoded() {
        String seedHash = "$2a$10$.FCUTHQTlX7YUclMVbKrBebxuE9i24cFoJOEC1Enq4Sx5pvhhFCou";
        assertTrue(new BCryptPasswordEncoder().matches("123456", seedHash));
    }
}
