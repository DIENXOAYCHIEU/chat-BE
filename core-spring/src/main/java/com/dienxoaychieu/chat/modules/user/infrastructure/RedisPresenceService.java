package com.dienxoaychieu.chat.modules.user.infrastructure;

import com.dienxoaychieu.chat.infrastructure.realtime.broker.PresenceHeartbeatPort;
import com.dienxoaychieu.chat.modules.user.application.port.PresencePort;
import com.dienxoaychieu.chat.modules.user.application.port.PresenceSnapshot;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import com.dienxoaychieu.chat.infrastructure.realtime.events.PresenceRealtimeEvents;
import com.dienxoaychieu.chat.infrastructure.realtime.events.PresenceUpdate;
import com.dienxoaychieu.chat.infrastructure.realtime.transport.RealtimeDestinations;
import com.dienxoaychieu.chat.infrastructure.realtime.transport.RealtimeEventPublisher;
import com.dienxoaychieu.chat.infrastructure.realtime.transport.RealtimePayload;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RedisPresenceService implements PresenceHeartbeatPort, PresencePort {

    private final RedisPresenceStore presenceStore;
    private final UserRepository userRepository;
    private final RealtimeEventPublisher realtimeEventPublisher;

    public void markOnline(String username) {
        if (username == null || username.isBlank()) return;

        LocalDateTime now = LocalDateTime.now();
        boolean wasOffline = presenceStore.addOnlineUser(username, now);

        if (wasOffline) {
            publishPresence(username, PresenceRealtimeEvents.USER_ONLINE, true, now);
        }
    }

    @Transactional
    public void markOffline(String username) {
        if (username == null || username.isBlank()) return;

        LocalDateTime now = LocalDateTime.now();
        presenceStore.removeOnlineUser(username, now);

        userRepository.findByUsername(username).ifPresent(user -> {
            user.setLastActiveAt(now);
            userRepository.save(user);
            realtimeEventPublisher.broadcast(
                    RealtimeDestinations.PRESENCE,
                    RealtimePayload.of(
                            PresenceRealtimeEvents.USER_OFFLINE,
                            new PresenceUpdate(user.getId(), username, false, now)
                    )
            );
        });
    }

    public void touchPresence(String username) {
        if (username != null && !username.isBlank()) {
            presenceStore.addOnlineUser(username, LocalDateTime.now());
        }
    }

    public boolean isOnline(String username) {
        return (username != null && !username.isBlank()) && presenceStore.isOnline(username);
    }

    public LocalDateTime getLastSeen(String username) {
        return (username != null && !username.isBlank()) ? presenceStore.getLastSeen(username) : null;
    }

    public Map<String, PresenceSnapshot> getPresenceMap(Collection<String> usernames) {
        if (usernames == null || usernames.isEmpty()) {
            return Collections.emptyMap();
        }
        List<String> validUsernames = usernames.stream()
                .filter(Objects::nonNull)
                .filter(name -> !name.isBlank())
                .distinct()
                .toList();

        return validUsernames.isEmpty() ? Collections.emptyMap() : presenceStore.getSnapshots(validUsernames);
    }

    public <T> void applyPresence(
            Collection<T> items,
            Function<T, String> usernameExtractor,
            BiConsumer<T, PresenceSnapshot> applier
    ) {
        if (items == null || items.isEmpty()) {
            return;
        }
        List<String> usernames = items.stream()
                .map(usernameExtractor)
                .filter(Objects::nonNull)
                .distinct()
                .toList();
        Map<String, PresenceSnapshot> presenceMap = getPresenceMap(usernames);
        for (T item : items) {
            applier.accept(item, presenceMap.get(usernameExtractor.apply(item)));
        }
    }

    private void publishPresence(String username, String eventType, boolean online, LocalDateTime at) {
        userRepository.findByUsername(username).ifPresent(user ->
                realtimeEventPublisher.broadcast(
                        RealtimeDestinations.PRESENCE,
                        RealtimePayload.of(eventType, new PresenceUpdate(user.getId(), username, online, at))
                )
        );
    }
}
