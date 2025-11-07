package com.vozni.userservice.controller;

import com.vozni.userservice.model.entity.UserProfile;
import com.vozni.userservice.model.service.UserProfileService;
import com.vozni.userservice.security.CurrentUser;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user-profile")
@AllArgsConstructor
public class UserProfileController {
    private UserProfileService userProfileService;
    private CurrentUser currentUser;

    @GetMapping("/{id:\\d+}")
    public ResponseEntity<?> get(@PathVariable long id){
        return ResponseEntity.ok(userProfileService.find(id));
    }

    //@PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/findAll")
    public List<UserProfile> findAllUsers() {
        return userProfileService.findAll();
    }

    @PostMapping("/")
    public ResponseEntity<?> save(@RequestBody UserProfile userProfile){
        userProfile.setUserId(currentUser.getUserId());
        userProfileService.save(userProfile);
        return ResponseEntity.ok(userProfile);
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile() {
        System.out.println(currentUser.getUsername());
        return ResponseEntity.ok(userProfileService.getUserProfile(currentUser.getUserId()));
    }
}
