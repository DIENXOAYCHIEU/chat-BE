package com.dienxoaychieu.chat.infrastructure.security;

import java.util.Date;

// Cổng kiểm tra và thu hồi Access Token giúp Security & Application Layer không phụ thuộc trực tiếp vào Redis adapter (SOLID DIP)
public interface TokenRevocationPort {
    void revokeAccessTokens(Long userId, String username);

    boolean isTokenRevoked(Long userId, String username, Date issuedAt);
}
