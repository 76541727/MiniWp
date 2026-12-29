package com.miniwp.security;

import com.miniwp.common.BizException;

/**
 * 当前登录用户上下文，由 AuthInterceptor 写入、请求结束时清理。
 */
public final class UserContext {

    private static final ThreadLocal<LoginUser> HOLDER = new ThreadLocal<>();

    private UserContext() {
    }

    public static void set(LoginUser user) {
        HOLDER.set(user);
    }

    public static LoginUser get() {
        LoginUser user = HOLDER.get();
        if (user == null) {
            throw new BizException("8888", "登录已过期，请重新登录");
        }
        return user;
    }

    public static void clear() {
        HOLDER.remove();
    }

    public static boolean isAdmin() {
        LoginUser user = HOLDER.get();
        return user != null && "ADMIN".equals(user.getRole());
    }

    public static void requireAdmin() {
        if (!isAdmin()) {
            throw new BizException("403", "无权限执行该操作");
        }
    }
}
