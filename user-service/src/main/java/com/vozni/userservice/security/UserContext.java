package com.vozni.userservice.security;


public class UserContext {
    private static final ThreadLocal<UserInfo> CURRENT = new ThreadLocal<>();

    public static void set(UserInfo info) {
        CURRENT.set(info);
    }

    public static UserInfo get() {
        return CURRENT.get();
    }

    public static void clear() {
        CURRENT.remove();
    }
}