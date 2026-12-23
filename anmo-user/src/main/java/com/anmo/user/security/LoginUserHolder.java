package com.anmo.user.security;

import com.anmo.user.common.BizException;

/**
 * 当前登录用户上下文（请求级 ThreadLocal，由 {@link JwtAuthFilter} 填充与清理）。
 */
public final class LoginUserHolder {

    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();

    private LoginUserHolder() {
    }

    public static void set(Long userId) {
        USER_ID.set(userId);
    }

    /** 可能为 null（未登录且接口允许匿名时） */
    public static Long get() {
        return USER_ID.get();
    }

    /** 必须登录，否则抛 401 */
    public static Long require() {
        Long userId = USER_ID.get();
        if (userId == null) {
            throw BizException.unauthorized("请先登录");
        }
        return userId;
    }

    public static void clear() {
        USER_ID.remove();
    }
}
