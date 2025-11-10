package com.vozni.common.security;

public class SimpleSecurityContext {
    private static final ThreadLocal<UserContext> CTX = new ThreadLocal<>();

    public static void set(UserContext user) {
        CTX.set(user);
    }

    public static UserContext get() {
        return CTX.get();
    }

    public static void clear() {
        CTX.remove();
    }
}
