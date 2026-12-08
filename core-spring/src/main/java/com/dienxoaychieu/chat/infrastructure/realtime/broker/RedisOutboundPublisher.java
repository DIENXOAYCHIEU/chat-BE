package com.dienxoaychieu.chat.infrastructure.realtime.broker;

import com.dienxoaychieu.chat.infrastructure.properties.AppProperties;
import com.dienxoaychieu.chat.infrastructure.realtime.transport.RealtimeOutboundTransport;
import com.dienxoaychieu.chat.infrastructure.realtime.transport.RealtimePushEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

// Phát sự kiện RealtimePushEvent lên kênh Redis Pub/Sub chat:outbound sau khi transaction commit
@Component
@RequiredArgsConstructor
@Slf4j
public class RedisOutboundPublisher implements RealtimeOutboundTransport {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final AppProperties appProperties;

    @Override
    public void publish(RealtimePushEvent event) {
        if (TransactionSynchronizationManager.isSynchronizationActive()
                && TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    doPublish(event);
                }
            });
            return;
        }
        doPublish(event);
    }

    private void doPublish(RealtimePushEvent event) {
        String channel = appProperties.getRealtime().getChannels().getOutbound();
        try {
            String json = objectMapper.writeValueAsString(event);
            stringRedisTemplate.convertAndSend(channel, json);
            log.debug("Redis Outbound -> [{}]: {}", channel, json);
        } catch (JacksonException ex) {
            log.error("Không thể serialize RealtimePushEvent sang JSON để gửi lên Redis: {}", ex.getMessage(), ex);
        }
    }
}
