package org.vozni.userservice.model.service;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.vozni.userservice.model.entity.User;
import org.vozni.userservice.model.repository.UserDA;

import java.util.List;

@Service
@AllArgsConstructor
public class UserService {
    private UserDA userDA;


    public void save(User user){
        userDA.save(user);
    }

    public List<User> findAll() {
        return userDA.findAll();
    }

    public User find(long id) {
        return userDA.findById(id).orElseThrow();
    }


}
