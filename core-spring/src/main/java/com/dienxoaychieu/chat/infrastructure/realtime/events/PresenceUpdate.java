package com.dienxoaychieu.chat.infrastructure.realtime.events;

import java.time.LocalDateTime;

// Payload phát sự kiện thay đổi trạng thái online/offline tới kênh /topic/presence
public record PresenceUpdate(Long userId, String username, boolean online, LocalDateTime lastActiveAt) {
}
