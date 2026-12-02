package com.dienxoaychieu.chat.core.websocket;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WebSocketEventPublisher {

    private final ApplicationEventPublisher applicationEventPublisher;

    public void sendToUser(String username, String destination, WebSocketPayload<?> payload) {
        sendToUsers(List.of(username), destination, payload);
    }

    public void sendToUsers(Collection<String> usernames, String destination, WebSocketPayload<?> payload) {
        List<String> recipients = usernames.stream()
                .filter(Objects::nonNull)
                .filter(username -> !username.isBlank())
                .distinct()
                .collect(Collectors.toList());
        if (!recipients.isEmpty()) {
            applicationEventPublisher.publishEvent(
                    new WebSocketPushEvent(destination, recipients, false, payload)
            );
        }
    }

    public void broadcast(String destination, WebSocketPayload<?> payload) {
        applicationEventPublisher.publishEvent(
                new WebSocketPushEvent(destination, List.of(), true, payload)
        );
    }
}
