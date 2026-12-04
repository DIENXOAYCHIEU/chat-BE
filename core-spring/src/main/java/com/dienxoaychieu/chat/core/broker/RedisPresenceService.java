package com.dienxoaychieu.chat.core.broker;

import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.repositories.RoomRepository;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.core.realtime.PresenceUpdate;
import com.dienxoaychieu.chat.core.realtime.RealtimeDestinations;
import com.dienxoaychieu.chat.core.realtime.RealtimeEventPublisher;
import com.dienxoaychieu.chat.core.realtime.RealtimeEvents;
import com.dienxoaychieu.chat.core.realtime.RealtimePayload;
import java.nio.charset.StandardCharsets;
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
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@Slf4j
public class RedisPresenceService implements MessageListener {

    private final StringRedisTemplate stringRedisTemplate;
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final RealtimeEventPublisher realtimeEventPublisher;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional
    public void onMessage(Message message, byte[] pattern) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        try {
            JsonNode root = objectMapper.readTree(body);
            String username = root.path("username").asText("");
            if (username.isBlank()) {
                return;
            }
            boolean online = root.path("online").asBoolean(false);
            if (online) {
                markOnline(username);
            } else {
                markOffline(username);
            }
        } catch (Exception ex) {
            log.warn("Không thể xử lý bản tin presence từ Redis: {}", body, ex);
        }
    }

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
                                    RealtimeEvents.USER_ONLINE,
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
                            RealtimeEvents.USER_OFFLINE,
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

    public record PresenceSnapshot(boolean online, LocalDateTime lastSeen) {}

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

    public void syncRoomMembers(Long roomId) {
        if (roomId == null) {
            return;
        }
        List<RoomDetail> details = roomDetailRepository.findAllByRoomIdWithUser(roomId);
        String key = BrokerConstants.ROOM_MEMBERS_KEY_PREFIX + roomId;
        stringRedisTemplate.delete(key);
        if (!details.isEmpty()) {
            String[] usernames = details.stream()
                    .map(d -> d.getUser().getUsername())
                    .toArray(String[]::new);
            stringRedisTemplate.opsForSet().add(key, usernames);
        }
    }

    @EventListener(ApplicationReadyEvent.class)
    public void warmUpRoomMembersCache() {
        try {
            List<Room> rooms = roomRepository.findAll();
            for (Room room : rooms) {
                syncRoomMembers(room.getId());
            }
            log.info("Đã đồng bộ cache thành viên của {} phòng lên Redis", rooms.size());
        } catch (Exception ex) {
            log.warn("Không thể đồng bộ cache thành viên phòng lên Redis lúc khởi động: {}", ex.getMessage());
        }
    }
}
