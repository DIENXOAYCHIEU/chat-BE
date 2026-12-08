package com.dienxoaychieu.chat.infrastructure.realtime.broker;

import com.dienxoaychieu.chat.modules.user.domain.enums.RoleEnum;
import tools.jackson.databind.JsonNode;

// Sự kiện nội bộ mang danh tính người dùng đã xác thực tới các handler theo từng InboundEventType
public record InboundBrokerEvent(
        Long userId,
        String username,
        String displayName,
        RoleEnum role,
        Long roomId,
        InboundEventType eventType,
        JsonNode data
) {
    public boolean is(InboundEventType expectedType) {
        return this.eventType == expectedType;
    }
}
