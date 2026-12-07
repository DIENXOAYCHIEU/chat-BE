package com.dienxoaychieu.chat.shared.realtime.broker;

import com.dienxoaychieu.chat.shared.enums.RoleEnum;

// Thông tin danh tính người dùng tối giản cho luồng inbound Redis Stream
public record InboundUserContext(Long userId, String username, String displayName, RoleEnum role) {
}
