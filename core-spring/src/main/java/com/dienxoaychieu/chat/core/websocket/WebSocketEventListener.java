package com.dienxoaychieu.chat.core.websocket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@ConditionalOnProperty(
        prefix = "app.realtime",
        name = "spring-ws-enabled",
        havingValue = "true",
        matchIfMissing = true
)
@RequiredArgsConstructor
@Slf4j
public class WebSocketEventListener {

    private final SimpMessagingTemplate messagingTemplate;
    private final ObjectMapper objectMapper;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void sendAfterCommit(WebSocketPushEvent event) {
        if (event.broadcast()) {
            logPayload(event.destination(), event.payload());
            messagingTemplate.convertAndSend(event.destination(), event.payload());
            return;
        }

        if (event.usernames() == null || event.usernames().isEmpty()) {
            return;
        }

        String targetInfo = event.usernames().size() == 1
                ? "/user/" + event.usernames().iterator().next() + event.destination()
                : event.destination() + " (users: " + event.usernames().size() + ")";
        logPayload(targetInfo, event.payload());

        for (String username : event.usernames()) {
            messagingTemplate.convertAndSendToUser(username, event.destination(), event.payload());
        }
    }

    private void logPayload(String destination, Object payload) {
        if (!log.isInfoEnabled()) {
            return;
        }
        try {
            String prettyJson = objectMapper
                    .writerWithDefaultPrettyPrinter()
                    .writeValueAsString(payload);
            log.info("WS Send -> [{}]:\n{}", destination, prettyJson);
        } catch (JacksonException exception) {
            log.info("WS Send -> [{}]: {}", destination, payload, exception);
        }
    }
}
