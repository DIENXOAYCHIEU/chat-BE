package com.dienxoaychieu.chat.infrastructure.realtime.broker;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tools.jackson.databind.JsonNode;

// Envelope JSON nhận từ Redis Stream chat:inbound
@JsonIgnoreProperties(ignoreUnknown = true)
public record InboundEnvelope(
        String eventId,
        String type,
        Long userId,
        String username,
        Long roomId,
        Payload payload,
        String timestamp
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Payload(String event, JsonNode data) {
    }
}
