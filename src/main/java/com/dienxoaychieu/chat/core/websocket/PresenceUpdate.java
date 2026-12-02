package com.dienxoaychieu.chat.core.websocket;

import java.time.LocalDateTime;

public record PresenceUpdate(Long userId, String username, boolean online, LocalDateTime lastActiveAt) {
}
