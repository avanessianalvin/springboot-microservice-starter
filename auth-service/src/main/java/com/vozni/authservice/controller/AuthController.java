package com.vozni.authservice.controller;

import com.vozni.authservice.config.JwtProperties;
import com.vozni.authservice.model.entity.UserEntity;
import com.vozni.authservice.model.service.UserService;
import com.vozni.authservice.util.JwtUtil;
import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@AllArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final JwtProperties jwtProperties;
    private final PasswordEncoder passwordEncoder;
    private final UserService userService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.username(), request.password())
        );

        long duration = jwtProperties.getExpirationMs();

        JwtUtil.Token token = jwtUtil.generateToken(auth, duration);

        return ResponseEntity.ok(new AuthResponse(token.token(), token.expiresAt()));
    }

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignUpRequest signUpRequest){
        String encodedPassword = passwordEncoder.encode(signUpRequest.password);
        UserEntity user = new UserEntity()
                .setUsername(signUpRequest.username)
                .setPassword(encodedPassword)
                .setRoles(signUpRequest.roles)
                .setEnabled(true);
        userService.save(user);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/hello")
    public ResponseEntity<?> sayHello(){
        return ResponseEntity.ok("HELLO");
    }

    public record AuthRequest(String username, String password) {}
    public record AuthResponse(String jwtToken, Long expiresAt) {}

    public record SignUpRequest(String username, String password, Set<String> roles){}
}
