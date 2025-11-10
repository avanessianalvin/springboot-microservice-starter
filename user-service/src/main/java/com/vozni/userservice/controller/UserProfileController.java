package com.vozni.userservice.controller;


import com.vozni.userservice.model.entity.UserProfile;
import com.vozni.userservice.model.service.UserProfileService;
import lombok.AllArgsConstructor;


import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user-profile")
@AllArgsConstructor
public class UserProfileController extends BaseController {
    private UserProfileService userProfileService;
    @PostMapping()
    public UserProfile save(@RequestBody UserProfile userProfile){
        userProfile.setUserId(currentUser().getId());
        userProfileService.save(userProfile);
        return userProfile;
    }


    @GetMapping()
    public UserProfile getProfile() {
        return userProfileService.getUserProfile(currentUser().getId());
    }
}
