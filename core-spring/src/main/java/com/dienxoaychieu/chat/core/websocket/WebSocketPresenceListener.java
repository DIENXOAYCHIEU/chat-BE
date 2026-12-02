package com.dienxoaychieu.chat.core.websocket;

import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

@Component
@ConditionalOnProperty(
        prefix = "app.realtime",
        name = "spring-ws-enabled",
        havingValue = "true",
        matchIfMissing = true
)
@RequiredArgsConstructor
public class WebSocketPresenceListener {

    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;
    private final ConcurrentHashMap<String, Set<String>> sessionsByUsername = new ConcurrentHashMap<>();

    @EventListener
    public void onSessionConnected(SessionConnectedEvent event) {
        Principal principal = event.getUser();
        String sessionId = sessionId(event.getMessage().getHeaders());
        if (principal == null || sessionId == null) {
            return;
        }

        String username = principal.getName();
        AtomicBoolean becameOnline = new AtomicBoolean(false);
        sessionsByUsername.compute(username, (key, sessions) -> {
            Set<String> activeSessions = sessions == null ? ConcurrentHashMap.newKeySet() : sessions;
            boolean added = activeSessions.add(sessionId);
            becameOnline.set(added && activeSessions.size() == 1);
            return activeSessions;
        });

        if (becameOnline.get()) {
            userRepository.findByUsername(username).ifPresent(user -> publishPresence(user, true));
        }
    }

    @EventListener
    public void onSessionDisconnected(SessionDisconnectEvent event) {
        Principal principal = event.getUser();
        String sessionId = event.getSessionId();
        if (principal == null || sessionId == null) {
            return;
        }

        String username = principal.getName();
        AtomicBoolean becameOffline = new AtomicBoolean(false);
        sessionsByUsername.computeIfPresent(username, (key, sessions) -> {
            sessions.remove(sessionId);
            if (sessions.isEmpty()) {
                becameOffline.set(true);
                return null;
            }
            return sessions;
        });

        if (becameOffline.get()) {
            userRepository.findByUsername(username).ifPresent(user -> {
                user.setLastActiveAt(LocalDateTime.now());
                User savedUser = userRepository.save(user);
                publishPresence(savedUser, false);
            });
        }
    }

    private void publishPresence(User user, boolean online) {
        PresenceUpdate update = new PresenceUpdate(
                user.getId(),
                user.getUsername(),
                online,
                user.getLastActiveAt()
        );
        messagingTemplate.convertAndSend(
                WebSocketDestinations.PRESENCE,
                WebSocketPayload.of(
                        online ? WebSocketEvents.USER_ONLINE : WebSocketEvents.USER_OFFLINE,
                        update
                )
        );
    }

    private String sessionId(org.springframework.messaging.MessageHeaders headers) {
        return SimpMessageHeaderAccessor.getSessionId(headers);
    }
}
