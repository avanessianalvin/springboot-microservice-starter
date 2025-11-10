package com.vozni.common.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SimpleSecurityConfig {
    @Bean
    public SecurityAspect securityAspect() {
        return new SecurityAspect();
    }
}