package com.dienxoaychieu.chat.websocket;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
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

        for (String username : event.usernames()) {
            String destination = "/user/" + username + event.destination();
            logPayload(destination, event.payload());
            messagingTemplate.convertAndSendToUser(username, event.destination(), event.payload());
        }
    }

    private void logPayload(String destination, Object payload) {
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
