package com.dienxoaychieu.chat.infrastructure.security;

import com.dienxoaychieu.chat.modules.user.domain.enums.RoleEnum;
import com.dienxoaychieu.chat.infrastructure.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Date;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JwtService {

    private final SecretKey secretKey;
    private final Duration expiration;
    private final Duration refreshExpiration;

    public JwtService(JwtProperties jwtProperties) {
        this.secretKey = Keys.hmacShaKeyFor(jwtProperties.getSecret().getBytes(StandardCharsets.UTF_8));
        this.expiration = jwtProperties.getExpiration();
        this.refreshExpiration = jwtProperties.getRefreshExpiration();
    }

    public String generateToken(String username, String email, RoleEnum role) {
        return generateToken(null, username, email, role);
    }

    public String generateToken(Long userId, String username, String email, RoleEnum role) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expiration.toMillis());

        var builder = Jwts.builder()
                .subject(username)
                .claim("email", email)
                .claim("role", role.name())
                .issuedAt(now)
                .expiration(expiry);

        if (userId != null) {
            builder.claim("userId", userId);
        }

        return builder.signWith(secretKey).compact();
    }

    // Tạo Refresh Token cho phiên đăng nhập
    public String generateRefreshToken(String username) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + refreshExpiration.toMillis());

        return Jwts.builder()
                .subject(username)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey)
                .compact();
    }

    public Duration getExpiration() {
        return expiration;
    }

    public Duration getRefreshExpiration() {
        return refreshExpiration;
    }

    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public String extractUsername(String token) {
        return extractAllClaims(token).getSubject();
    }

    public Long extractUserId(String token) {
        Number userId = extractAllClaims(token).get("userId", Number.class);
        return userId != null ? userId.longValue() : null;
    }

    public Date extractIssuedAt(String token) {
        return extractAllClaims(token).getIssuedAt();
    }

    public String extractEmail(String token) {
        return extractAllClaims(token).get("email", String.class);
    }

    public RoleEnum extractRole(String token) {
        String roleName = extractAllClaims(token).get("role", String.class);
        return roleName != null ? RoleEnum.valueOf(roleName) : null;
    }

    public boolean isValid(String token) {
        try {
            extractAllClaims(token);
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
