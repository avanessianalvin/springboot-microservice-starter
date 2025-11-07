package com.vozni.authservice.model.service;

import com.vozni.authservice.exception.UserAlreadyExistsException;
import com.vozni.authservice.model.entity.UserEntity;
import com.vozni.authservice.model.repository.UserDA;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
@AllArgsConstructor
public class UserService {

    private final UserDA userDA;
    public Optional<UserEntity> findByUsername(String username) {
        return userDA.findByUsername(username);
    }

    public void save(UserEntity user) {
        if (userDA.existsByUsername(user.getUsername())){
            //throw new UserAlreadyExistsException("Username already taken");
        }
        user.setId(UUID.randomUUID());
        userDA.save(user);
    }
}
