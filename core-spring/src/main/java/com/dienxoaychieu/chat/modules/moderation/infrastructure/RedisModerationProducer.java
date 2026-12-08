package com.dienxoaychieu.chat.modules.moderation.infrastructure;

import com.dienxoaychieu.chat.modules.message.domain.model.Message;
import com.dienxoaychieu.chat.modules.moderation.application.port.AiModerationPort;
import com.dienxoaychieu.chat.infrastructure.properties.AppProperties;
import com.dienxoaychieu.chat.infrastructure.realtime.broker.BrokerConstants;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.databind.ObjectMapper;

// Đẩy tin nhắn sang Redis Stream moderation:tasks cho AI Moderation Worker xử lý bất đồng bộ
@Component
@RequiredArgsConstructor
@Slf4j
public class RedisModerationProducer implements AiModerationPort {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final AppProperties appProperties;

    @Override
    public void enqueueForAiModeration(Message message) {
        if (message == null || message.getId() == null) {
            return;
        }

        ModerationTaskPayload payload = ModerationTaskPayload.from(message);

        if (TransactionSynchronizationManager.isSynchronizationActive()
                && TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    sendToStream(payload);
                }
            });
            return;
        }
        sendToStream(payload);
    }

    private void sendToStream(ModerationTaskPayload payload) {
        String streamKey = appProperties.getModeration().getStream().getTasks();
        try {
            String json = objectMapper.writeValueAsString(payload);
            stringRedisTemplate.opsForStream().add(
                    streamKey,
                    Map.of(BrokerConstants.STREAM_FIELD_PAYLOAD, json)
            );
            log.debug("Đã đẩy tin nhắn {} lên Redis Stream kiểm duyệt AI [{}]", payload.messageId(), streamKey);
        } catch (Exception ex) {
            log.warn("Không thể đẩy tin nhắn {} sang Redis Stream AI ({}): {}",
                    payload.messageId(), streamKey, ex.getMessage());
        }
    }
}
