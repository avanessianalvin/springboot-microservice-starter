package com.vozni.userservice.controller;

import com.vozni.userservice.model.entity.UserProfile;
import com.vozni.userservice.model.service.UserProfileService;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@EnableMethodSecurity
@PreAuthorize("hasRole('ADMIN')")
@AllArgsConstructor
@RequestMapping("/user-profiles")
public class UserProfileAdminController {

    private UserProfileService userProfileService;

    @GetMapping()
    public List<UserProfile> getAll(){
        return userProfileService.findAll();
    }

    @PostMapping()
    public UserProfile save(@RequestBody UserProfile userProfile){
        userProfileService.save(userProfile);
        return userProfile;
    }

    @DeleteMapping()
    public void delete(@RequestBody UserProfile userProfile){
        userProfileService.remove(userProfile);
    }

    @GetMapping("/{uuid}")
    public UserProfile get(@PathVariable("uuid") String uuid ){
        return userProfileService.findByUuid(uuid);
    }

}
