package com.dienxoaychieu.chat.infrastructure.realtime.transport;

import java.util.List;

// Sự kiện outbound đầy đủ đẩy từ Spring Boot sang Redis Pub/Sub (chat:outbound)
public record RealtimePushEvent(
        String destination,
        List<String> usernames,
        boolean broadcast,
        RealtimePayload<?> payload
) {
    public RealtimePushEvent {
        usernames = usernames == null ? List.of() : List.copyOf(usernames);
    }
}
