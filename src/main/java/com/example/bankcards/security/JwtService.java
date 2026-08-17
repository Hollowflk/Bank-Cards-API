package com.example.bankcards.security;

import com.example.bankcards.entity.User;
import com.example.bankcards.service.impl.UserServiceImpl;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class JwtService {

    @Value("${token.signing.secret}")
    private String token;

    @Value("${token.signing.expiration}")
    private int lifeTime;

    private SecretKey secretKey;
    private final UserServiceImpl userService;

    @PostConstruct
    public void init() {
        this.secretKey = Keys.hmacShaKeyFor(token.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(String username) {
        Optional<User> optionalUser = userService.findUserByUsername(username);
        User user = optionalUser.get();
        return Jwts.builder()
                .subject(user.getUsername())
                .claim("Role", user.getRole().getRole())
                .issuedAt(new Date())
                .expiration(new Date((new Date()).getTime() + lifeTime))
                .signWith(secretKey)
                .compact();
    }


    public String getUserFromToken(String token) {
        return Jwts.parser().verifyWith(secretKey).build()
                .parseSignedClaims(token)
                .getPayload()
                .getSubject();
    }

    public boolean validateJwtToken(String token) {
        try {
            Jwts.parser().verifyWith(secretKey).build().parseSignedClaims(token);
            return true;
        } catch (JwtException e) {
            log.error("JWT validation error: {}", e.getMessage());
        }
        return false;
    }
}
