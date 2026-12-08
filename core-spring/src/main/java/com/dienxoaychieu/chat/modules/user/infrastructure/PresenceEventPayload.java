package com.dienxoaychieu.chat.modules.user.infrastructure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

// Payload sự kiện trạng thái trực tuyến nhận từ Redis Pub/Sub chat:presence
@JsonIgnoreProperties(ignoreUnknown = true)
public record PresenceEventPayload(
        String username,
        boolean online
) {
    public boolean hasValidUsername() {
        return username != null && !username.isBlank();
    }
}
