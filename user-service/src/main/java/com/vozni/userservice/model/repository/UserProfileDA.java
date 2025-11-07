package com.vozni.userservice.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.vozni.userservice.model.entity.UserProfile;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface UserProfileDA extends JpaRepository<UserProfile,Long> {
    Optional<UserProfile> findByUserId(UUID id);
}
