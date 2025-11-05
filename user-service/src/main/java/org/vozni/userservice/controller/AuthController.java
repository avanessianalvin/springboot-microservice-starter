package org.vozni.userservice.controller;

import lombok.AllArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.vozni.userservice.model.entity.User;
import org.vozni.userservice.model.service.UserService;

@RestController
@AllArgsConstructor
@RequestMapping("/auth")
public class AuthController {
    private UserService userService;
    private PasswordEncoder passwordEncoder;

    @PostMapping("/signup")
    public User signup(@RequestBody User user){
        String password = passwordEncoder.encode(user.getPassword());
        user.setPassword(password);
        userService.save(user);
        return user;
    }

    @GetMapping("/hello")
    public String hello(){
        return "HELLO";
    }

}
