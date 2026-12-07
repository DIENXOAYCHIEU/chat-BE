package com.dienxoaychieu.chat.shared.security;

import java.util.Date;

// Cổng kiểm tra Access Token bị thu hồi giúp Security Layer không phụ thuộc module auth (SOLID DIP)
public interface TokenRevocationPort {
    boolean isTokenRevoked(Long userId, String username, Date issuedAt);
}
