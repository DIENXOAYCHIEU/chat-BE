package com.dienxoaychieu.chat.core.broker.moderation;

import com.dienxoaychieu.chat.core.broker.BrokerConstants;
import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.ModerationAlert;
import com.dienxoaychieu.chat.core.enums.ModerationActionEnum;
import com.dienxoaychieu.chat.core.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.core.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.core.enums.ViolationCategoryEnum;
import com.dienxoaychieu.chat.core.properties.AppProperties;
import com.dienxoaychieu.chat.core.repositories.MessageRepository;
import com.dienxoaychieu.chat.core.repositories.ModerationAlertRepository;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

// Nhận kết quả chấm điểm từ AI Worker trên Redis Stream moderation:results và tạo ModerationAlert
@Component
@RequiredArgsConstructor
@Slf4j
public class RedisModerationResultConsumer implements StreamListener<String, MapRecord<String, String, String>> {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final AppProperties appProperties;
    private final MessageRepository messageRepository;
    private final ModerationAlertRepository moderationAlertRepository;

    @Override
    @Transactional
    public void onMessage(MapRecord<String, String, String> record) {
        String streamKey = appProperties.getModeration().getStream().getResults();
        String group = appProperties.getModeration().getStream().getGroup();

        try {
            JsonNode root = extractPayload(record.getValue());
            if (root == null || !root.hasNonNull("messageId")) {
                return;
            }

            long messageId = root.path("messageId").asLong();
            double score = root.path("aiConfidenceScore").asDouble(0.0);
            boolean flagged = root.path("flagged").asBoolean(false)
                    || score >= appProperties.getModeration().getAiFlagThreshold();
            if (!flagged) {
                return;
            }

            Message message = messageRepository.findById(messageId).orElse(null);
            if (message == null || message.getSender() == null) {
                return;
            }

            ViolationCategoryEnum category = parseCategory(root.path("category").asText("OTHER"));
            String aiSummary = root.hasNonNull("aiSummary")
                    ? root.path("aiSummary").asText()
                    : "AI phát hiện dấu hiệu vi phạm (" + category.name() + ")";

            ModerationAlert alert = ModerationAlert.builder()
                    .targetType(ModerationTargetTypeEnum.MESSAGE)
                    .targetId(message.getId())
                    .offender(message.getSender())
                    .room(message.getRoom())
                    .category(category)
                    .aiConfidenceScore(score)
                    .aiSummary(aiSummary)
                    .flaggedContent(message.getContent() != null ? message.getContent() : message.getFileUrl())
                    .status(ModerationStatusEnum.PENDING)
                    .actionTaken(ModerationActionEnum.NONE)
                    .build();
            moderationAlertRepository.save(alert);
        } catch (Exception ex) {
            log.error("Lỗi xử lý kết quả kiểm duyệt AI từ Redis Stream {} (recordId={}): {}",
                    streamKey, record.getId(), ex.getMessage(), ex);
        } finally {
            stringRedisTemplate.opsForStream().acknowledge(streamKey, group, record.getId());
        }
    }

    private JsonNode extractPayload(Map<String, String> values) throws Exception {
        String rawPayload = values.get(BrokerConstants.STREAM_FIELD_PAYLOAD);
        if (rawPayload != null && !rawPayload.isBlank()) {
            return objectMapper.readTree(rawPayload);
        }
        return objectMapper.valueToTree(values);
    }

    private ViolationCategoryEnum parseCategory(String rawCategory) {
        if (rawCategory == null || rawCategory.isBlank()) {
            return ViolationCategoryEnum.OTHER;
        }
        try {
            return ViolationCategoryEnum.valueOf(rawCategory.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return ViolationCategoryEnum.OTHER;
        }
    }
}
