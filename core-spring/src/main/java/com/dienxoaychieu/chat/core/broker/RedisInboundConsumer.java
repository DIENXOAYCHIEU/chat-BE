package com.dienxoaychieu.chat.core.broker;

import com.dienxoaychieu.chat.config.AppProperties;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.interfaces.IInboundEventHandler;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
@Slf4j
public class RedisInboundConsumer implements StreamListener<String, MapRecord<String, String, String>> {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final AppProperties appProperties;
    private final IBaseUserService baseUserService;
    private final Map<String, IInboundEventHandler> handlerMap = new HashMap<>();

    public RedisInboundConsumer(
            StringRedisTemplate stringRedisTemplate,
            ObjectMapper objectMapper,
            AppProperties appProperties,
            IBaseUserService baseUserService,
            List<IInboundEventHandler> handlers) {
        this.stringRedisTemplate = stringRedisTemplate;
        this.objectMapper = objectMapper;
        this.appProperties = appProperties;
        this.baseUserService = baseUserService;
        for (IInboundEventHandler handler : handlers) {
            for (String event : handler.supportedEvents()) {
                this.handlerMap.put(event.trim().toUpperCase(), handler);
            }
        }
    }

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

            String eventName = envelope.payload().event().trim().toUpperCase();
            IInboundEventHandler handler = handlerMap.get(eventName);
            if (handler == null) {
                log.warn("Không hỗ trợ loại inbound event: {}", eventName);
                return;
            }

            User user = baseUserService.findByUsername(envelope.username().trim());
            baseUserService.validateAndAutoUnlockIfExpired(user);

            runAsUser(user, () -> handler.handle(user, envelope.roomId(), eventName, envelope.payload().data()));
        } catch (Exception ex) {
            log.error("Lỗi xử lý sự kiện từ Redis Stream {} (recordId={}): {}",
                    streamKey, record.getId(), ex.getMessage(), ex);
        } finally {
            stringRedisTemplate.opsForStream().acknowledge(streamKey, group, record.getId());
        }
    }

    private void runAsUser(User user, Runnable action) {
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
                user.getUsername(),
                null,
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);
        try {
            action.run();
        } finally {
            SecurityContextHolder.clearContext();
        }
    }
}
