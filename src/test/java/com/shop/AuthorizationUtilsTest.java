package com.shop;

import com.shop.common.AuthorizationUtils;
import com.shop.common.BusinessException;
import com.shop.common.UserContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 商品写接口使用管理员角色的权限测试。
 */
class AuthorizationUtilsTest {

    @AfterEach
    void clearContext() {
        UserContext.clear();
    }

    /** 普通体验用户不能执行商品修改类操作。 */
    @Test
    void shouldRejectNormalUser() {
        UserContext.setRole("USER");
        BusinessException exception = assertThrows(
                BusinessException.class,
                () -> AuthorizationUtils.requireAdmin("修改商品")
        );
        assertEquals(403, exception.getCode());
    }

    /** 管理员可以继续执行商品管理操作。 */
    @Test
    void shouldAllowAdmin() {
        UserContext.setRole("ADMIN");
        assertDoesNotThrow(() -> AuthorizationUtils.requireAdmin("修改商品"));
    }
}
