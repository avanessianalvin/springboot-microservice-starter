package org.vozni.userservice.model.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.vozni.userservice.model.entity.User;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class UserServiceTest {
    @Autowired
    UserService userService;

    @Test
    void save() {
        User user = new User()
                .setUsername("user")
                .setPassword("password")
                .setRoles(Set.of("USER"))
                .setEmail("user@a.a");
        userService.save(user);
        assertNotNull(user);
        assert user.getId()>0;

    }

    @Test
    void findAll() {
        List<User> all = userService.findAll();
        assertNotNull(all);
    }

    @Test
    void find() {
        assert(userService.find(355).getUsername().equals("alvin"));
    }
}