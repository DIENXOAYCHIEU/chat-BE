package com.dienxoaychieu.chat.core.broker.moderation;

import com.dienxoaychieu.chat.core.broker.BrokerConstants;
import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.properties.AppProperties;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.databind.ObjectMapper;

// Đẩy tin nhắn sang Redis Stream moderation:tasks cho AI Moderation Worker xử lý bất đồng bộ
@Component
@RequiredArgsConstructor
@Slf4j
public class RedisModerationProducer {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final AppProperties appProperties;

    public void enqueueForAiModeration(Message message) {
        if (message == null || message.getId() == null) {
            return;
        }

        Map<String, Object> payload = new HashMap<>();
        payload.put("messageId", message.getId());
        payload.put("roomId", message.getRoom() != null ? message.getRoom().getId() : null);
        payload.put("senderId", message.getSender() != null ? message.getSender().getId() : null);
        payload.put("senderUsername", message.getSender() != null ? message.getSender().getUsername() : null);
        payload.put("type", message.getType().name());
        payload.put("content", message.getContent());
        payload.put("fileUrl", message.getFileUrl());
        payload.put("createdAt", message.getCreatedAt() != null ? message.getCreatedAt().toString() : null);

        if (TransactionSynchronizationManager.isSynchronizationActive()
                && TransactionSynchronizationManager.isActualTransactionActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    sendAsync(payload);
                }
            });
            return;
        }
        sendAsync(payload);
    }

    @Async
    protected void sendAsync(Map<String, Object> payload) {
        String streamKey = appProperties.getModeration().getStream().getTasks();
        try {
            String json = objectMapper.writeValueAsString(payload);
            stringRedisTemplate.opsForStream().add(
                    streamKey,
                    Map.of(BrokerConstants.STREAM_FIELD_PAYLOAD, json)
            );
            log.debug("Đã đẩy tin nhắn {} lên Redis Stream kiểm duyệt AI [{}]", payload.get("messageId"), streamKey);
        } catch (Exception ex) {
            log.warn("Không thể đẩy tin nhắn {} sang Redis Stream AI ({}): {}",
                    payload.get("messageId"), streamKey, ex.getMessage());
        }
    }
}
