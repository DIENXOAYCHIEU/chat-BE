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
                    .ifPresent(msg -> saveAlert(msg, result));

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

    private void saveAlert(Message message, ModerationResultPayload result) {
        ViolationCategoryEnum category = result.resolvedCategory();
        ModerationAlert alert = ModerationAlert.builder()
                .targetType(ModerationTargetTypeEnum.MESSAGE)
                .targetId(message.getId())
                .offender(message.getSender())
                .room(message.getRoom())
                .category(category)
                .aiConfidenceScore(result.aiConfidenceScore())
                .aiSummary(result.resolvedSummary(category))
                .flaggedContent(message.getContent() != null ? message.getContent() : message.getFileUrl())
                .status(ModerationStatusEnum.PENDING)
                .actionTaken(ModerationActionEnum.NONE)
                .build();
        moderationAlertRepository.save(alert);
    }
}
