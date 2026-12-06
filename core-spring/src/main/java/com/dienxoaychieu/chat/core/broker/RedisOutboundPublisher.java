package com.dienxoaychieu.chat.core.broker;

import com.dienxoaychieu.chat.core.properties.AppProperties;
import com.dienxoaychieu.chat.core.realtime.RealtimePushEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

@Component
@RequiredArgsConstructor
@Slf4j
public class RedisOutboundPublisher {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final AppProperties appProperties;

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
