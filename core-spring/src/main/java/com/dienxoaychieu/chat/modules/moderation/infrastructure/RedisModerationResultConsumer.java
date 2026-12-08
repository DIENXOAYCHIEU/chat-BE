package com.dienxoaychieu.chat.modules.moderation.infrastructure;

import com.dienxoaychieu.chat.infrastructure.properties.AppProperties;
import com.dienxoaychieu.chat.infrastructure.realtime.broker.BrokerConstants;
import com.dienxoaychieu.chat.infrastructure.realtime.broker.ModerationResultStreamListener;
import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.message.domain.repository.MessageRepository;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationActionEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ViolationCategoryEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.entity.ModerationAlert;
import com.dienxoaychieu.chat.modules.moderation.domain.repository.ModerationAlertRepository;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

// Nhận kết quả chấm điểm từ AI Worker trên Redis Stream moderation:results và tạo ModerationAlert (chống trùng lặp)
@Component
@RequiredArgsConstructor
@Slf4j
public class RedisModerationResultConsumer implements ModerationResultStreamListener {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final AppProperties appProperties;
    private final MessageRepository messageRepository;
    private final ModerationAlertRepository moderationAlertRepository;

    @Override
    public void onMessage(MapRecord<String, String, String> record) {
        String streamKey = appProperties.getModeration().getStream().getResults();
        String group = appProperties.getModeration().getStream().getGroup();

        try {
            ModerationResultPayload result = parsePayload(record.getValue());
            if (result.messageId() == null || !result.isViolated(appProperties.getModeration().getAiFlagThreshold())) {
                return;
            }

            messageRepository.findById(result.messageId())
                    .filter(msg -> msg.getSender() != null)
                    .ifPresent(msg -> saveAlertIdempotently(msg, result));

        } catch (Exception ex) {
            log.error("Lỗi xử lý kết quả kiểm duyệt AI từ Redis Stream {} (recordId={}): {}",
                    streamKey, record.getId(), ex.getMessage(), ex);
        } finally {
            stringRedisTemplate.opsForStream().acknowledge(streamKey, group, record.getId());
        }
    }

    private ModerationResultPayload parsePayload(Map<String, String> values) throws Exception {
        String rawPayload = values.get(BrokerConstants.STREAM_FIELD_PAYLOAD);
        String json = (rawPayload != null && !rawPayload.isBlank())
                ? rawPayload
                : objectMapper.writeValueAsString(values);
        return objectMapper.readValue(json, ModerationResultPayload.class);
    }

    private void saveAlertIdempotently(Message message, ModerationResultPayload result) {
        ViolationCategoryEnum category = result.resolvedCategory();
        String idempotencyKey = "AI:" + message.getId() + ":" + category.name();
        if (moderationAlertRepository.existsByAiIdempotencyKey(idempotencyKey)) {
            log.debug("Bỏ qua cảnh báo AI trùng lặp cho messageId={}, category={}", message.getId(), category);
            return;
        }

        ModerationAlert alert = ModerationAlert.builder()
                .targetType(ModerationTargetTypeEnum.MESSAGE)
                .targetId(message.getId())
                .offender(message.getSender())
                .room(message.getRoom())
                .category(category)
                .aiConfidenceScore(result.aiConfidenceScore())
                .aiSummary(result.resolvedSummary(category))
                .aiIdempotencyKey(idempotencyKey)
                .flaggedContent(message.getContent() != null ? message.getContent() : message.getFileUrl())
                .status(ModerationStatusEnum.PENDING)
                .actionTaken(ModerationActionEnum.NONE)
                .build();
        try {
            moderationAlertRepository.save(alert);
        } catch (DataIntegrityViolationException ex) {
            log.debug("Cảnh báo AI đã được ghi bởi consumer khác (idempotencyKey={})", idempotencyKey);
        }
    }
}
