package org.vozni.userservice.controller;

import lombok.AllArgsConstructor;
import org.apache.catalina.realm.GenericPrincipal;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.vozni.userservice.model.entity.User;
import org.vozni.userservice.model.service.UserService;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/user")
@AllArgsConstructor
public class UserController {
    private UserService userService;
    private PasswordEncoder passwordEncoder;

    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable long id, Authentication authentication){
        return ResponseEntity.ok(userService.find(id));
    }

    @GetMapping("/findAll")
    @PreAuthorize("hasRole('ADMIN')")
    public List<User> findAllUsers() {
        return userService.findAll();
    }

    @PostMapping()
    public ResponseEntity<?> save(@RequestBody User user){
        userService.save(user);
        return ResponseEntity.ok(user);
    }
}
