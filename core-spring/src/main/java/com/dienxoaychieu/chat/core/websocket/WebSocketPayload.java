package com.dienxoaychieu.chat.core.websocket;

import java.time.LocalDateTime;

public record WebSocketPayload<T>(String event, T data, LocalDateTime timestamp) {

    public static <T> WebSocketPayload<T> of(String event, T data) {
        return new WebSocketPayload<>(event, data, LocalDateTime.now());
    }
}
