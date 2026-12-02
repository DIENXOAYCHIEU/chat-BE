package com.dienxoaychieu.chat.core.realtime;

import java.util.List;

public record RealtimePushEvent(
        String destination,
        List<String> usernames,
        boolean broadcast,
        RealtimePayload<?> payload
) {
    public RealtimePushEvent {
        usernames = usernames == null ? List.of() : List.copyOf(usernames);
    }
}
