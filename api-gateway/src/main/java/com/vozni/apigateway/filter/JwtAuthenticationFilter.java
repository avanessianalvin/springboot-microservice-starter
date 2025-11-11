package com.vozni.apigateway.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.UUID;

@Component
public class JwtAuthenticationFilter implements GlobalFilter {

    private static final String SECRET_KEY = "thisismysecretkeythatnoonecangeusswhatitis";

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();

        // Allow public paths (like login/register)
        if (request.getURI().getPath().startsWith("/auth")) {
            return chain.filter(exchange);
        }

        String authHeader = request.getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }

        String token = authHeader.substring(7);
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(Keys.hmacShaKeyFor(SECRET_KEY.getBytes()))
                    .build()
                    .parseClaimsJws(token)
                    .getBody();

            // Add user info to headers for downstream services
            ServerHttpRequest modifiedRequest = exchange.getRequest().mutate()
                    .headers(httpHeaders -> {
                        // remove any existing sensitive headers
                        httpHeaders.remove("X-User-Id");
                        httpHeaders.remove("X-Username");
                        httpHeaders.remove("X-Roles");
                        httpHeaders.remove(HttpHeaders.AUTHORIZATION);
                        httpHeaders.remove(HttpHeaders.COOKIE);
                        httpHeaders.remove(HttpHeaders.SET_COOKIE);

                        // trace and timing
                        String traceId = exchange.getRequest().getHeaders().getFirst("X-Trace-Id");
                        if (traceId == null || traceId.isBlank()) {
                            traceId = UUID.randomUUID().toString();
                        }
                        httpHeaders.add("X-Trace-Id", traceId);
                        httpHeaders.add("X-Request-Start", String.valueOf(System.currentTimeMillis()));

                        // add sanitized user info from JWT claims
                        httpHeaders.add("X-User-Id", sanitizeHeader(claims.getSubject(), 64));
                        httpHeaders.add("X-Username", sanitizeHeader(claims.get("username").toString(), 128));
                        httpHeaders.add("X-Roles", sanitizeHeader(String.join(",", (List<String>) claims.get("roles")), 512));
                    })
                    .build();

            return chain.filter(exchange.mutate().request(modifiedRequest).build());

        } catch (JwtException e) {
            exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
            return exchange.getResponse().setComplete();
        }
    }

    private String sanitizeHeader(String value, int maxLen) {
        if (value == null) return "";
        String cleaned = value.replaceAll("[\\r\\n]", "");
        if (cleaned.length() > maxLen) return cleaned.substring(0, maxLen);
        return cleaned;
    }
}

