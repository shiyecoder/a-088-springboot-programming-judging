package com.oj.common;

import io.jsonwebtoken.Claims;

/**
 * 当前登录用户上下文（基于 ThreadLocal）
 */
public class UserContext {

    private static final ThreadLocal<Claims> HOLDER = new ThreadLocal<>();

    public static void set(Claims claims) {
        HOLDER.set(claims);
    }

    public static Claims get() {
        return HOLDER.get();
    }

    /** 获取当前用户ID */
    public static Long getUserId() {
        Claims c = HOLDER.get();
        return c == null ? null : Long.valueOf(c.get("userId").toString());
    }

    /** 获取当前用户名 */
    public static String getUsername() {
        Claims c = HOLDER.get();
        return c == null ? null : c.get("username").toString();
    }

    /** 获取当前角色 */
    public static String getRole() {
        Claims c = HOLDER.get();
        return c == null ? null : c.get("role").toString();
    }

    public static void clear() {
        HOLDER.remove();
    }
}
