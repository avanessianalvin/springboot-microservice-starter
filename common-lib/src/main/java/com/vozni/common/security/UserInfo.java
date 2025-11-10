package com.vozni.common.security;

import java.util.Set;

public record UserInfo(
        String id,
        String username,
        Set<String> roles) {}
