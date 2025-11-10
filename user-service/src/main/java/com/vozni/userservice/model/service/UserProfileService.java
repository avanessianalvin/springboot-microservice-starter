package com.vozni.userservice.model.service;

import com.vozni.userservice.model.entity.UserProfile;
import com.vozni.userservice.model.repository.UserProfileDA;
import lombok.AllArgsConstructor;
import org.apache.catalina.User;
import org.springframework.stereotype.Service;
import com.vozni.userservice.exception.ResourceNotFoundException;

import java.util.List;
import java.util.UUID;

@Service
@AllArgsConstructor
public class UserProfileService {
    private UserProfileDA userProfileDA;


    public void save(UserProfile userProfile){
        userProfileDA.save(userProfile);
    }

    public List<UserProfile> findAll() {
        return userProfileDA.findAll();
    }

    public UserProfile find(long id) {
        return userProfileDA.findById(id).orElseThrow(()-> new ResourceNotFoundException("User not found"));
    }
    public UserProfile getUserProfile(UUID userId) {
        return userProfileDA.findByUserId(userId).orElseThrow(()-> new ResourceNotFoundException("Profile not found"));
    }

    public UserProfile findByUuid(String uuid) {
        return userProfileDA.findByUserId(UUID.fromString(uuid)).orElseThrow(()->new ResourceNotFoundException("Profile not found"));
    }

    public void remove(UserProfile userProfile) {
        userProfileDA.delete(userProfile);
    }
}
