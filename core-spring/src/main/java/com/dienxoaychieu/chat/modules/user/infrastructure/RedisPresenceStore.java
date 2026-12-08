package com.dienxoaychieu.chat.modules.user.infrastructure;

import com.dienxoaychieu.chat.infrastructure.realtime.broker.BrokerConstants;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import com.dienxoaychieu.chat.modules.user.application.port.PresenceSnapshot;

@Component
@RequiredArgsConstructor
@Slf4j
public class RedisPresenceStore {

    private final StringRedisTemplate stringRedisTemplate;

    // Trả về true nếu user trước đó đang offline (vừa được thêm mới vào Set)
    public boolean addOnlineUser(String username, LocalDateTime at) {
        try {
            Long added = stringRedisTemplate.opsForSet().add(BrokerConstants.ONLINE_USERS_KEY, username);
            setLastSeen(username, at);
            return added != null && added > 0;
        } catch (Exception ex) {
            log.debug("Lỗi ghi online Redis cho {}: {}", username, ex.getMessage());
            return false;
        }
    }

    public void removeOnlineUser(String username, LocalDateTime at) {
        try {
            stringRedisTemplate.opsForSet().remove(BrokerConstants.ONLINE_USERS_KEY, username);
            setLastSeen(username, at);
        } catch (Exception ex) {
            log.debug("Lỗi xóa online Redis cho {}: {}", username, ex.getMessage());
        }
    }

    public void setLastSeen(String username, LocalDateTime at) {
        stringRedisTemplate.opsForValue().set(BrokerConstants.LAST_SEEN_KEY_PREFIX + username, at.toString());
    }

    public boolean isOnline(String username) {
        try {
            return Boolean.TRUE.equals(stringRedisTemplate.opsForSet().isMember(BrokerConstants.ONLINE_USERS_KEY, username));
        } catch (Exception ex) {
            return false;
        }
    }

    public LocalDateTime getLastSeen(String username) {
        try {
            return parseDateTime(stringRedisTemplate.opsForValue().get(BrokerConstants.LAST_SEEN_KEY_PREFIX + username));
        } catch (Exception ex) {
            return null;
        }
    }

    public Map<String, PresenceSnapshot> getSnapshots(List<String> validUsernames) {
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
                String rawLastSeen = (lastSeenValues != null && i < lastSeenValues.size()) ? lastSeenValues.get(i) : null;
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
