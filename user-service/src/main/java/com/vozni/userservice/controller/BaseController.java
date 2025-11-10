package com.vozni.userservice.controller;

import com.vozni.userservice.security.CustomUserDetails;
import org.springframework.security.core.context.SecurityContextHolder;

public abstract class BaseController {
    protected CustomUserDetails currentUser() {
        return (CustomUserDetails) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }
}
