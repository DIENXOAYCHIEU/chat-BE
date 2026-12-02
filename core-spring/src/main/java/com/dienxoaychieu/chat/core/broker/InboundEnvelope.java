package com.dienxoaychieu.chat.core.broker;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import tools.jackson.databind.JsonNode;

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
