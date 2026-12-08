package com.dienxoaychieu.chat.modules.user.infrastructure;

import com.dienxoaychieu.chat.infrastructure.realtime.broker.PresenceChannelMessageListener;
import java.nio.charset.StandardCharsets;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

// Lắng nghe kênh Redis Pub/Sub presence và cập nhật trạng thái online/offline
@Component
@RequiredArgsConstructor
@Slf4j
public class RedisPresenceListener implements PresenceChannelMessageListener {

    private final RedisPresenceService redisPresenceService;
    private final ObjectMapper objectMapper;

    @Override
    public void onMessage(Message message, byte[] pattern) {
        String body = new String(message.getBody(), StandardCharsets.UTF_8);
        try {
            PresenceEventPayload payload = objectMapper.readValue(body, PresenceEventPayload.class);
            if (payload == null || !payload.hasValidUsername()) {
                return;
            }
            if (payload.online()) {
                redisPresenceService.markOnline(payload.username());
            } else {
                redisPresenceService.markOffline(payload.username());
            }
        } catch (Exception ex) {
            log.warn("Không thể xử lý bản tin presence từ Redis: {}", body, ex);
        }
    }
}
