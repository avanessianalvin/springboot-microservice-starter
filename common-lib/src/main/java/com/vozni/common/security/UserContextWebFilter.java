package com.vozni.common.security;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class UserContextWebFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        try {
            HttpServletRequest req = (HttpServletRequest) request;
            String userId = req.getHeader("X-User-Id");
            String username = req.getHeader("X-Username");
            Set<String> roles = Arrays.stream(req.getHeader("X-Roles").split(",")).collect(Collectors.toSet());
            if (userId != null) {
                UserInfo userInfo = new UserInfo(userId, username, roles);
                UserContext.set(userInfo);
            }
            chain.doFilter(request, response);
        } finally {
            UserContext.clear();
        }
    }
}

