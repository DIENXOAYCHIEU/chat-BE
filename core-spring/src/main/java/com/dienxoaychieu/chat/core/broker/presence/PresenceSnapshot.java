package com.dienxoaychieu.chat.core.broker.presence;

import java.time.LocalDateTime;

// Ảnh chụp trạng thái trực tuyến và thời điểm hoạt động gần nhất của một người dùng
public record PresenceSnapshot(boolean online, LocalDateTime lastSeen) {
}
