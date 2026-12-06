package com.dienxoaychieu.chat.core.broker.presence;

import com.dienxoaychieu.chat.core.broker.BrokerConstants;
import com.dienxoaychieu.chat.core.realtime.RealtimeDestinations;
import com.dienxoaychieu.chat.core.realtime.events.PresenceRealtimeEvents;
import com.dienxoaychieu.chat.core.realtime.events.PresenceUpdate;
import com.dienxoaychieu.chat.core.realtime.transport.RealtimeEventPublisher;
import com.dienxoaychieu.chat.core.realtime.transport.RealtimePayload;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Quản lý và truy vấn trạng thái trực tuyến (online / lastSeen) của người dùng trên Redis
@Service
@RequiredArgsConstructor
@Slf4j
public class RedisPresenceService {

    private final StringRedisTemplate stringRedisTemplate;
    private final UserRepository userRepository;
    private final RealtimeEventPublisher realtimeEventPublisher;

    public void markOnline(String username) {
        LocalDateTime now = LocalDateTime.now();
        boolean wasOffline = !isOnline(username);

        stringRedisTemplate.opsForSet().add(BrokerConstants.ONLINE_USERS_KEY, username);
        stringRedisTemplate.opsForValue().set(BrokerConstants.LAST_SEEN_KEY_PREFIX + username, now.toString());

        if (wasOffline) {
            userRepository.findByUsername(username).ifPresent(user ->
                    realtimeEventPublisher.broadcast(
                            RealtimeDestinations.PRESENCE,
                            RealtimePayload.of(
                                    PresenceRealtimeEvents.USER_ONLINE,
                                    new PresenceUpdate(user.getId(), username, true, now)
                            )
                    )
            );
        }
    }

    @Transactional
    public void markOffline(String username) {
        LocalDateTime now = LocalDateTime.now();
        stringRedisTemplate.opsForSet().remove(BrokerConstants.ONLINE_USERS_KEY, username);
        stringRedisTemplate.opsForValue().set(BrokerConstants.LAST_SEEN_KEY_PREFIX + username, now.toString());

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
            stringRedisTemplate.opsForSet().add(BrokerConstants.ONLINE_USERS_KEY, username);
            stringRedisTemplate.opsForValue().set(
                    BrokerConstants.LAST_SEEN_KEY_PREFIX + username,
                    LocalDateTime.now().toString()
            );
        }
    }

    public boolean isOnline(String username) {
        if (username == null || username.isBlank()) {
            return false;
        }
        try {
            Boolean member = stringRedisTemplate.opsForSet().isMember(BrokerConstants.ONLINE_USERS_KEY, username);
            return Boolean.TRUE.equals(member);
        } catch (Exception ex) {
            log.debug("Không thể đọc trạng thái online từ Redis cho {}: {}", username, ex.getMessage());
            return false;
        }
    }

    // Lấy mốc thời gian hoạt động cuối cùng từ Redis presence:last_seen:<username>
    public LocalDateTime getLastSeen(String username) {
        if (username == null || username.isBlank()) {
            return null;
        }
        try {
            String raw = stringRedisTemplate.opsForValue().get(BrokerConstants.LAST_SEEN_KEY_PREFIX + username);
            return parseDateTime(raw);
        } catch (Exception ex) {
            log.debug("Không thể đọc last_seen từ Redis cho {}: {}", username, ex.getMessage());
            return null;
        }
    }

    // Lấy trạng thái online và lastSeen hàng loạt từ Redis theo danh sách username
    public Map<String, PresenceSnapshot> getPresenceMap(Collection<String> usernames) {
        if (usernames == null || usernames.isEmpty()) {
            return Collections.emptyMap();
        }
        List<String> validUsernames = usernames.stream()
                .filter(Objects::nonNull)
                .filter(name -> !name.isBlank())
                .distinct()
                .toList();
        if (validUsernames.isEmpty()) {
            return Collections.emptyMap();
        }

        try {
            Set<String> onlineUsers = stringRedisTemplate.opsForSet().members(BrokerConstants.ONLINE_USERS_KEY);
            List<String> keys = validUsernames.stream()
                    .map(name -> BrokerConstants.LAST_SEEN_KEY_PREFIX + name)
                    .toList();
            List<String> lastSeenValues = stringRedisTemplate.opsForValue().multiGet(keys);

            Map<String, PresenceSnapshot> result = new HashMap<>(validUsernames.size());
            for (int i = 0; i < validUsernames.size(); i++) {
                String username = validUsernames.get(i);
                boolean online = onlineUsers != null && onlineUsers.contains(username);
                String rawLastSeen = (lastSeenValues != null && i < lastSeenValues.size())
                        ? lastSeenValues.get(i)
                        : null;
                result.put(username, new PresenceSnapshot(online, parseDateTime(rawLastSeen)));
            }
            return result;
        } catch (Exception ex) {
            log.warn("Không thể đọc trạng thái presence hàng loạt từ Redis: {}", ex.getMessage());
            return Collections.emptyMap();
        }
    }

    private LocalDateTime parseDateTime(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalDateTime.parse(raw.trim());
        } catch (Exception ex) {
            return null;
        }
    }
}
