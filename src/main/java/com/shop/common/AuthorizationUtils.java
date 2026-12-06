package com.shop.common;

/**
 * 接口级角色校验工具。
 */
public final class AuthorizationUtils {

    private AuthorizationUtils() {
    }

    /**
     * 仅允许管理员继续执行，普通体验用户会收到 403 响应。
     */
    public static void requireAdmin(String operation) {
        if (!UserContext.isAdmin()) {
            throw new BusinessException(403, "体验用户无权" + operation);
        }
    }
}
