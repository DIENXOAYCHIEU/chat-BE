package com.dienxoaychieu.chat.core.realtime;

import com.dienxoaychieu.chat.core.broker.RedisOutboundPublisher;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RealtimeEventPublisher {

    private final RedisOutboundPublisher redisOutboundPublisher;

    public void sendToUser(String username, String destination, RealtimePayload<?> payload) {
        if (username == null || username.isBlank()) {
            return;
        }
        sendToUsers(List.of(username), destination, payload);
    }

    public void sendToUsers(Collection<String> usernames, String destination, RealtimePayload<?> payload) {
        if (usernames == null || usernames.isEmpty()) {
            return;
        }
        List<String> recipients = usernames.stream()
                .filter(Objects::nonNull)
                .filter(username -> !username.isBlank())
                .distinct()
                .toList();
        if (!recipients.isEmpty()) {
            redisOutboundPublisher.publish(
                    new RealtimePushEvent(destination, recipients, false, payload)
            );
        }
    }

    public void broadcast(String destination, RealtimePayload<?> payload) {
        redisOutboundPublisher.publish(
                new RealtimePushEvent(destination, List.of(), true, payload)
        );
    }
}
