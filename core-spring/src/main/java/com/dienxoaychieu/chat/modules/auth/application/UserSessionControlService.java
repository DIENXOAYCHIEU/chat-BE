package com.dienxoaychieu.chat.modules.auth.application;

import com.dienxoaychieu.chat.modules.auth.broker.RedisTokenRevocationAdapter;
import com.dienxoaychieu.chat.modules.user.domain.User;
import com.dienxoaychieu.chat.shared.realtime.events.ControlRealtimeEvents;
import com.dienxoaychieu.chat.shared.realtime.events.ForceDisconnectPayload;
import com.dienxoaychieu.chat.shared.realtime.transport.RealtimeDestinations;
import com.dienxoaychieu.chat.shared.realtime.transport.RealtimeEventPublisher;
import com.dienxoaychieu.chat.shared.realtime.transport.RealtimePayload;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

// Điều phối thu hồi phiên đăng nhập (Redis Blacklist + FORCE_DISCONNECT tới realtime-go)
@Service
@RequiredArgsConstructor
public class UserSessionControlService {

    private final RedisTokenRevocationAdapter redisTokenRevocationAdapter;
    private final RealtimeEventPublisher realtimeEventPublisher;

    public void blacklistAndForceDisconnect(User user, String reason) {
        if (user == null) return;
        blacklistAndForceDisconnect(user.getId(), user.getUsername(), reason);
    }

    public void blacklistAndForceDisconnect(Long userId, String username, String reason) {
        if (userId == null && (username == null || username.isBlank())) {
            return;
        }

        redisTokenRevocationAdapter.revokeAccessTokens(userId, username);

        String disconnectReason = (reason != null && !reason.isBlank())
                ? reason
                : "Phiên đăng nhập của bạn đã bị quản trị viên kết thúc";

        ForceDisconnectPayload payload = new ForceDisconnectPayload(
                userId != null ? userId : 0L,
                username,
                disconnectReason
        );
        realtimeEventPublisher.sendToUser(
                username,
                RealtimeDestinations.USER_CONTROL,
                RealtimePayload.of(ControlRealtimeEvents.FORCE_DISCONNECT, payload)
        );
    }
}
