package org.vozni.userservice.model.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.vozni.userservice.model.entity.User;

import java.util.Optional;

@Repository
public interface UserDA extends JpaRepository<User,Long> {
    Optional<User> findByUsername(String username);
}
