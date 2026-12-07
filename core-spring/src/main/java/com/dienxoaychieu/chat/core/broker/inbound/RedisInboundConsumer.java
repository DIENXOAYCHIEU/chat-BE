package com.dienxoaychieu.chat.core.broker.inbound;

import com.dienxoaychieu.chat.core.broker.BrokerConstants;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.properties.AppProperties;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.security.SecurityContextHelper;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

// Lắng nghe sự kiện từ Redis Stream chat:inbound và phát InboundBrokerEvent cho các handler xử lý
@Component
@RequiredArgsConstructor
@Slf4j
public class RedisInboundConsumer implements StreamListener<String, MapRecord<String, String, String>> {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final AppProperties appProperties;
    private final BaseUserService baseUserService;
    private final ApplicationEventPublisher eventPublisher;

    @Override
    public void onMessage(MapRecord<String, String, String> record) {
        String streamKey = appProperties.getRealtime().getChannels().getInbound();
        String group = appProperties.getRealtime().getChannels().getInboundGroup();

        try {
            String rawJson = record.getValue().get(BrokerConstants.STREAM_FIELD_EVENT);
            if (rawJson == null || rawJson.isBlank()) {
                rawJson = objectMapper.writeValueAsString(record.getValue());
            }

            InboundEnvelope envelope = objectMapper.readValue(rawJson, InboundEnvelope.class);
            if (envelope == null || envelope.username() == null || envelope.username().isBlank()
                    || envelope.payload() == null || envelope.payload().event() == null) {
                log.warn("Bỏ qua bản tin chat:inbound sai định dạng: id={}", record.getId());
                return;
            }

            Optional<InboundEventType> eventType = InboundEventType.fromRaw(envelope.payload().event());
            if (eventType.isEmpty()) {
                log.warn("Không hỗ trợ loại inbound event: {}", envelope.payload().event());
                return;
            }

            User user = baseUserService.findByUsername(envelope.username().trim());
            baseUserService.validateAndAutoUnlockIfExpired(user);

            InboundBrokerEvent brokerEvent = new InboundBrokerEvent(
                    user, envelope.roomId(), eventType.get(), envelope.payload().data()
            );
            SecurityContextHelper.runAsUser(
                    user.getUsername(),
                    user.getRole(),
                    () -> eventPublisher.publishEvent(brokerEvent)
            );
        } catch (Exception ex) {
            log.error("Lỗi xử lý sự kiện từ Redis Stream {} (recordId={}): {}",
                    streamKey, record.getId(), ex.getMessage(), ex);
        } finally {
            stringRedisTemplate.opsForStream().acknowledge(streamKey, group, record.getId());
        }
    }
}
