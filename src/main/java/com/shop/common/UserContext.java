package com.shop.common;

/**
 * 保存一次请求内的当前用户 ID，请求结束后由拦截器清理。
 */
public final class UserContext {

    /** 每个请求线程独立保存当前用户 ID。 */
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();

    /** 每个请求线程独立保存当前用户角色。 */
    private static final ThreadLocal<String> ROLE = new ThreadLocal<>();

    private UserContext() {
    }

    /** 写入当前请求的用户 ID。 */
    public static void setUserId(Long userId) {
        USER_ID.set(userId);
    }

    /** 获取当前请求的用户 ID。 */
    public static Long getUserId() {
        return USER_ID.get();
    }

    /** 写入当前请求的用户角色。 */
    public static void setRole(String role) {
        ROLE.set(role);
    }

    /** 判断当前请求是否来自管理员。 */
    public static boolean isAdmin() {
        return "ADMIN".equals(ROLE.get());
    }

    /** 请求结束时清理线程变量，避免线程复用造成数据串扰。 */
    public static void clear() {
        USER_ID.remove();
        ROLE.remove();
    }
}
