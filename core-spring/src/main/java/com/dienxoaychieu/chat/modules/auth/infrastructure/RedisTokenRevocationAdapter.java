package com.dienxoaychieu.chat.modules.auth.infrastructure;

import com.dienxoaychieu.chat.infrastructure.properties.JwtProperties;
import com.dienxoaychieu.chat.infrastructure.realtime.broker.BrokerConstants;
import com.dienxoaychieu.chat.modules.auth.application.port.TokenRevocationPort;
import java.time.Duration;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

// Adapter giao tiếp Redis đọc/ghi danh sách thu hồi Access Token (auth:blacklist:*)
@Component
@RequiredArgsConstructor
@Slf4j
public class RedisTokenRevocationAdapter implements TokenRevocationPort {

    private final StringRedisTemplate stringRedisTemplate;
    private final JwtProperties jwtProperties;

    @Override
    public void revokeAccessTokens(Long userId, String username) {
        Duration ttl = jwtProperties.getExpiration();
        String revokedAtMillis = String.valueOf(System.currentTimeMillis());

        try {
            if (userId != null) {
                stringRedisTemplate.opsForValue().set(
                        BrokerConstants.ACCESS_BLACKLIST_USER_PREFIX + userId,
                        revokedAtMillis,
                        ttl
                );
            }
            if (username != null && !username.isBlank()) {
                stringRedisTemplate.opsForValue().set(
                        BrokerConstants.ACCESS_BLACKLIST_USERNAME_PREFIX + username,
                        revokedAtMillis,
                        ttl
                );
            }
        } catch (Exception ex) {
            log.warn("Không thể ghi blacklist Access Token lên Redis cho userId={}: {}", userId, ex.getMessage());
        }
    }

    @Override
    public boolean isTokenRevoked(Long userId, String username, Date issuedAt) {
        try {
            String revokedAtRaw = null;
            if (userId != null) {
                revokedAtRaw = stringRedisTemplate.opsForValue()
                        .get(BrokerConstants.ACCESS_BLACKLIST_USER_PREFIX + userId);
            }
            if (revokedAtRaw == null && username != null && !username.isBlank()) {
                revokedAtRaw = stringRedisTemplate.opsForValue()
                        .get(BrokerConstants.ACCESS_BLACKLIST_USERNAME_PREFIX + username);
            }
            if (revokedAtRaw == null) {
                return false;
            }
            long revokedAtMillis = Long.parseLong(revokedAtRaw);
            return issuedAt == null || issuedAt.getTime() <= revokedAtMillis;
        } catch (Exception ex) {
            log.debug("Không thể kiểm tra blacklist Redis (bỏ qua): {}", ex.getMessage());
            return false;
        }
    }
}
