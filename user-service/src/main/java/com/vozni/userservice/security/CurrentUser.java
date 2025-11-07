package com.vozni.userservice.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.RequestScope;

import java.util.UUID;

@Component
@RequestScope
public class CurrentUser {

    private final UUID userId;
    private final String username;

    public CurrentUser(HttpServletRequest request) {
        String userIdHeader = request.getHeader("X-User-Id");
        if (userIdHeader == null) {
            throw new IllegalStateException("Missing X-User-Id header");
        }
        this.userId = UUID.fromString(userIdHeader);
        this.username = request.getHeader("X-Username");
    }

    public UUID getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }
}

