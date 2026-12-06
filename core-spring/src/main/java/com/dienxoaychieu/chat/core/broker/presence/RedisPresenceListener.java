package com.dienxoaychieu.chat.core.broker.presence;

import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

// Lắng nghe kênh Redis Pub/Sub presence và cập nhật trạng thái online/offline
@Component
@RequiredArgsConstructor
@Slf4j
public class RedisPresenceListener implements MessageListener {

    private final RedisPresenceService redisPresenceService;
    private final ObjectMapper objectMapper;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        try {
            JsonNode root = objectMapper.readTree(body);
            String username = root.path("username").asString("");
            if (username.isBlank()) {
                return;
            }
            boolean online = root.path("online").asBoolean(false);
            if (online) {
                redisPresenceService.markOnline(username);
            } else {
                redisPresenceService.markOffline(username);
            }
        } catch (Exception ex) {
            log.warn("Không thể xử lý bản tin presence từ Redis: {}", body, ex);
        }
    }
}
