package com.dienxoaychieu.chat.core.broker;

import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.repositories.RoomRepository;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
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
@ConditionalOnProperty(prefix = "app.realtime", name = "go-broker-enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class RedisPresenceService implements MessageListener {

    public static final String ONLINE_USERS_KEY = "presence:online";
    public static final String LAST_SEEN_KEY_PREFIX = "presence:last_seen:";
    public static final String ROOM_MEMBERS_KEY_PREFIX = "room:members:";

    private final StringRedisTemplate stringRedisTemplate;
    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;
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
        stringRedisTemplate.opsForSet().add(ONLINE_USERS_KEY, username);
        stringRedisTemplate.opsForValue().set(LAST_SEEN_KEY_PREFIX + username, LocalDateTime.now().toString());
    }

    @Transactional
    public void markOffline(String username) {
        LocalDateTime now = LocalDateTime.now();
        stringRedisTemplate.opsForSet().remove(ONLINE_USERS_KEY, username);
        stringRedisTemplate.opsForValue().set(LAST_SEEN_KEY_PREFIX + username, now.toString());

        userRepository.findByUsername(username).ifPresent(user -> {
            user.setLastActiveAt(now);
            userRepository.save(user);
        });
    }

    public void touchPresence(String username) {
        if (username != null && !username.isBlank()) {
            markOnline(username);
        }
    }

    public boolean isOnline(String username) {
        Boolean member = stringRedisTemplate.opsForSet().isMember(ONLINE_USERS_KEY, username);
        return Boolean.TRUE.equals(member);
    }

    public void syncRoomMembers(Long roomId) {
        if (roomId == null) {
            return;
        }
        List<RoomDetail> details = roomDetailRepository.findAllByRoomIdWithUser(roomId);
        String key = ROOM_MEMBERS_KEY_PREFIX + roomId;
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
