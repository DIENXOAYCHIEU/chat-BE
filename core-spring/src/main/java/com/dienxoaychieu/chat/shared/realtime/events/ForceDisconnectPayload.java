package com.dienxoaychieu.chat.shared.realtime.events;

// Payload ngắt kết nối phiên người dùng tức thời qua kênh điều khiển realtime
public record ForceDisconnectPayload(
        Long userId,
        String username,
        String reason
) {}
