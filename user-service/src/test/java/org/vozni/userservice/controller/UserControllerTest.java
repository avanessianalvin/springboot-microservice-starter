package org.vozni.userservice.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.http.ResponseEntity;
import org.vozni.userservice.model.entity.User;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class UserControllerTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void getUserInfo() {
        TestRestTemplate authRestTemplate = restTemplate.withBasicAuth("alvin", "password");
        ResponseEntity<User> forEntity = authRestTemplate.getForEntity("http://localhost:" + port + "/user-service/user/355", User.class);
        assertThat(forEntity.getBody().getUsername().equals("alvin"));
    }
}