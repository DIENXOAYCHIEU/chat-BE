package com.dienxoaychieu.chat.infrastructure.realtime.broker;

import com.dienxoaychieu.chat.modules.user.domain.enums.RoleEnum;

// Thông tin danh tính người dùng tối giản cho luồng inbound Redis Stream
public record InboundUserContext(Long userId, String username, String displayName, RoleEnum role) {
}
