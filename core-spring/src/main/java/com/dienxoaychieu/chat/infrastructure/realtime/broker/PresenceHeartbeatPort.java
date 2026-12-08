package com.dienxoaychieu.chat.infrastructure.realtime.broker;

// Cổng ghi nhận nhịp tim online khi nhận sự kiện PING từ gateway (SOLID DIP)
public interface PresenceHeartbeatPort {
    void touchPresence(String username);
}
