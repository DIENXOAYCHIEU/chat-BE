package com.dienxoaychieu.chat.core.services.user;

import com.dienxoaychieu.chat.core.broker.BrokerConstants;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.properties.JwtProperties;
import com.dienxoaychieu.chat.core.realtime.RealtimeDestinations;
import com.dienxoaychieu.chat.core.realtime.events.ControlRealtimeEvents;
import com.dienxoaychieu.chat.core.realtime.events.ForceDisconnectPayload;
import com.dienxoaychieu.chat.core.realtime.transport.RealtimeEventPublisher;
import com.dienxoaychieu.chat.core.realtime.transport.RealtimePayload;
import java.time.Duration;
import java.util.Date;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserSessionControlService {

    private final StringRedisTemplate stringRedisTemplate;
    private final JwtProperties jwtProperties;
    private final RealtimeEventPublisher realtimeEventPublisher;

    // Đưa userId/username vào danh sách thu hồi tạm thời trên Redis và gửi FORCE_DISCONNECT tới realtime-go
    public void blacklistAndForceDisconnect(User user, String reason) {
        if (user == null) {
            return;
        }

        writeBlacklistEntries(user);

        String disconnectReason = (reason != null && !reason.isBlank())
                ? reason
                : "Phiên đăng nhập của bạn đã bị quản trị viên kết thúc";

        ForceDisconnectPayload payload = new ForceDisconnectPayload(
                user.getId() != null ? user.getId() : 0L,
                user.getUsername(),
                disconnectReason
        );
        realtimeEventPublisher.sendToUser(
                user.getUsername(),
                RealtimeDestinations.USER_CONTROL,
                RealtimePayload.of(ControlRealtimeEvents.FORCE_DISCONNECT, payload)
        );
    }

    private void writeBlacklistEntries(User user) {
        Duration ttl = jwtProperties.getExpiration();
        String revokedAtMillis = String.valueOf(System.currentTimeMillis());

        try {
            if (user.getId() != null) {
                stringRedisTemplate.opsForValue().set(
                        BrokerConstants.ACCESS_BLACKLIST_USER_PREFIX + user.getId(),
                        revokedAtMillis,
                        ttl
                );
            }
            if (user.getUsername() != null && !user.getUsername().isBlank()) {
                stringRedisTemplate.opsForValue().set(
                        BrokerConstants.ACCESS_BLACKLIST_USERNAME_PREFIX + user.getUsername(),
                        revokedAtMillis,
                        ttl
                );
            }
        } catch (Exception ex) {
            log.warn("Không thể ghi blacklist Access Token lên Redis cho userId={}: {}", user.getId(), ex.getMessage());
        }
    }

    // Kiểm tra Access Token đã bị thu hồi trước thời điểm blacklist trên Redis hay chưa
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
