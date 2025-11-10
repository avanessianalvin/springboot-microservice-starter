package com.vozni.userservice.filter;

import com.vozni.userservice.security.CustomUserDetails;
import com.vozni.userservice.security.UserContext;
import com.vozni.userservice.security.UserInfo;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Component
public class UserContextWebFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        String userId = req.getHeader("X-User-Id");
        String username = req.getHeader("X-Username");
        String roles = req.getHeader("X-Roles");
        if (userId != null && roles != null) {

            List<GrantedAuthority> authorities = Arrays.stream(roles.split(","))
                    .map(s -> (GrantedAuthority) new SimpleGrantedAuthority(s))
                    .toList();

            CustomUserDetails userDetails = new CustomUserDetails(UUID.fromString(userId), username, authorities);
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(userDetails, null, authorities);

            SecurityContextHolder.getContext().setAuthentication(auth);
        }
        chain.doFilter(request, response);
    }
}

