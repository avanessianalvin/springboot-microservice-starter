package com.vozni.authservice.util;

import com.vozni.authservice.security.CustomUserDetails;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class JwtUtil {

    // In production, load this from env or config
    private final String SECRET_KEY = "thisismysecretkeythatnoonecangeusswhatitis";

    /**
     * Generates JWT with user UUID as subject
     */
    public String generateToken(Authentication auth, Date issueDate, long durationInMills) {
        CustomUserDetails principal = (CustomUserDetails) auth.getPrincipal();

        return Jwts.builder()
                .setSubject(principal.getId().toString()) // <--- user.id as subject
                .claim("username", auth.getName()) // optional, human-readable
                .claim("roles", auth.getAuthorities().stream()
                        .map(GrantedAuthority::getAuthority).toList())
                .setIssuedAt(issueDate)
                .setExpiration(new Date(issueDate.getTime() + durationInMills))
                .signWith(Keys.hmacShaKeyFor(SECRET_KEY.getBytes()), SignatureAlgorithm.HS256)
                .compact();
    }

    public Token generateToken(Authentication auth, long durationInMills){
        Date issueDate = new Date();
        Date expireDate = new Date(System.currentTimeMillis() + durationInMills);
        String t = generateToken(auth, issueDate, durationInMills);
        return new Token(t, issueDate.getTime(), expireDate.getTime());
    }

    public Claims extractClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY.getBytes())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public record Token(String token, long issuedAt, long expiresAt){}

}
