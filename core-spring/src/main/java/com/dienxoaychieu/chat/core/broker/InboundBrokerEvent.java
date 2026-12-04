package com.dienxoaychieu.chat.core.broker;

import com.dienxoaychieu.chat.core.entities.User;
import tools.jackson.databind.JsonNode;

/**
 * Sự kiện nội bộ mang thông điệp inbound từ Redis Stream tới các handler theo loại sự kiện.
 */
public record InboundBrokerEvent(User user, Long roomId, String event, JsonNode data) {
}
