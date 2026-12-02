package com.dienxoaychieu.chat.core.websocket;

import java.util.List;

public record WebSocketPushEvent(
        String destination,
        List<String> usernames,
        boolean broadcast,
        WebSocketPayload<?> payload
) {
    public WebSocketPushEvent {
        usernames = usernames == null ? List.of() : List.copyOf(usernames);
    }
}
