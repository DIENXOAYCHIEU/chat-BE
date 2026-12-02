package com.dienxoaychieu.chat.core.broker;

import com.dienxoaychieu.chat.config.AppProperties;
import com.dienxoaychieu.chat.core.websocket.WebSocketPushEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@ConditionalOnProperty(prefix = "app.realtime", name = "go-broker-enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class RedisOutboundPublisher {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final AppProperties appProperties;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    public void publishAfterCommit(WebSocketPushEvent event) {
        String channel = appProperties.getRealtime().getChannels().getOutbound();
        try {
            String json = objectMapper.writeValueAsString(event);
            stringRedisTemplate.convertAndSend(channel, json);
            log.debug("Redis Outbound -> [{}]: destination={}, broadcast={}, recipients={}",
                    channel, event.destination(), event.broadcast(), event.usernames().size());
        } catch (JacksonException ex) {
            log.error("Không thể serialize WebSocketPushEvent để gửi lên Redis channel {}", channel, ex);
        } catch (Exception ex) {
            log.error("Lỗi khi đẩy WebSocketPushEvent lên Redis channel {}", channel, ex);
        }
    }
}
