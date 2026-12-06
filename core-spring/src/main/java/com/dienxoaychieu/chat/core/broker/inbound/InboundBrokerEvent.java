package com.dienxoaychieu.chat.core.broker.inbound;

import com.dienxoaychieu.chat.core.entities.User;
import tools.jackson.databind.JsonNode;

// Sự kiện nội bộ mang thông điệp inbound đã xác thực tới các handler theo từng InboundEventType
public record InboundBrokerEvent(User user, Long roomId, InboundEventType eventType, JsonNode data) {

    public boolean is(InboundEventType expectedType) {
        return this.eventType == expectedType;
    }
}
