package com.dienxoaychieu.chat.infrastructure.realtime.transport;

import java.time.LocalDateTime;

// Envelope payload chuẩn gửi tới client qua kênh WebSocket/STOMP
public record RealtimePayload<T>(String event, T data, LocalDateTime timestamp) {

    public static <T> RealtimePayload<T> of(String event, T data) {
        return new RealtimePayload<>(event, data, LocalDateTime.now());
    }
}
