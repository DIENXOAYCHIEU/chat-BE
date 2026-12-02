package com.dienxoaychieu.chat.core.websocket;

import com.dienxoaychieu.chat.config.AppProperties;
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
    private final AppProperties appProperties;

    public void sendToUser(String username, String destination, WebSocketPayload<?> payload) {
        sendToUsers(List.of(username), destination, payload);
    }

    public void sendToUsers(Collection<String> usernames, String destination, WebSocketPayload<?> payload) {
        if (!isRealtimeEnabled()) {
            return;
        }
        List<String> recipients = usernames.stream()
                .filter(Objects::nonNull)
                .filter(username -> !username.isBlank())
                .distinct()
                .collect(Collectors.toList());
        if (!recipients.isEmpty()) {
            // Phát sự kiện nội bộ để WebSocketEventListener (Spring WS) và/hoặc RedisOutboundPublisher (Go Gateway) xử lý AFTER_COMMIT
            applicationEventPublisher.publishEvent(
                    new WebSocketPushEvent(destination, recipients, false, payload)
            );
        }
    }

    public void broadcast(String destination, WebSocketPayload<?> payload) {
        if (!isRealtimeEnabled()) {
            return;
        }
        applicationEventPublisher.publishEvent(
                new WebSocketPushEvent(destination, List.of(), true, payload)
        );
    }

    private boolean isRealtimeEnabled() {
        AppProperties.Realtime realtime = appProperties.getRealtime();
        return realtime.isSpringWsEnabled() || realtime.isGoBrokerEnabled();
    }
}
