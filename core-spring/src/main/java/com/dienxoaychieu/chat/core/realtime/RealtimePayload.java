package com.dienxoaychieu.chat.core.realtime;

import java.time.LocalDateTime;

public record RealtimePayload<T>(String event, T data, LocalDateTime timestamp) {

    public static <T> RealtimePayload<T> of(String event, T data) {
        return new RealtimePayload<>(event, data, LocalDateTime.now());
    }
}
