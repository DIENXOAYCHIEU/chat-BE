package com.dienxoaychieu.chat.core.broker;

import com.dienxoaychieu.chat.common.enums.MessageTypeEnum;
import com.dienxoaychieu.chat.common.interfaces.ICreate;
import com.dienxoaychieu.chat.common.interfaces.IUpdate;
import com.dienxoaychieu.chat.config.AppProperties;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IBaseRoomService;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageCreateRequest;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.modules.user.dtos.message.TypingEventPayload;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomUpdateLastMsgDtRequest;
import com.dienxoaychieu.chat.modules.user.services.message.helper.MessageRealtimeHelper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Component
@ConditionalOnProperty(prefix = "app.realtime", name = "go-broker-enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class RedisInboundConsumer implements StreamListener<String, MapRecord<String, String, String>> {

    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;
    private final AppProperties appProperties;

    private final IBaseUserService baseUserService;
    private final IBaseRoomService baseRoomService;
    private final ICreate<MessageResponse, MessageCreateRequest> messageCreateService;
    private final IUpdate<RoomMemberResponse, RoomUpdateLastMsgDtRequest> roomUpdateLastMsgDtService;
    private final MessageRealtimeHelper messageRealtimeHelper;
    private final RedisPresenceService redisPresenceService;

    @Override
    public void onMessage(MapRecord<String, String, String> record) {
        String streamKey = appProperties.getRealtime().getChannels().getInbound();
        String group = appProperties.getRealtime().getChannels().getInboundGroup();

        try {
            String rawJson = record.getValue().get("event");
            if (rawJson == null || rawJson.isBlank()) {
                rawJson = objectMapper.writeValueAsString(record.getValue());
            }

            JsonNode root = objectMapper.readTree(rawJson);
            String type = root.path("type").asText("");
            String username = root.path("username").asText("");
            Long roomId = root.hasNonNull("roomId") ? root.path("roomId").asLong() : null;
            JsonNode payload = root.path("payload");

            if (username.isBlank() || type.isBlank()) {
                log.warn("Bỏ qua sự kiện chat:inbound thiếu type hoặc username: id={}", record.getId());
                ack(streamKey, group, record);
                return;
            }

            dispatch(type, username, roomId, payload);
            ack(streamKey, group, record);
        } catch (Exception ex) {
            log.error("Lỗi xử lý sự kiện từ Redis Stream {} (recordId={}): {}",
                    streamKey, record.getId(), ex.getMessage(), ex);
            ack(streamKey, group, record);
        }
    }

    private void dispatch(String type, String username, Long roomId, JsonNode payload) {
        User user = baseUserService.findByUsername(username);
        baseUserService.validateAndAutoUnlockIfExpired(user);

        switch (type) {
            case "MESSAGE" -> handleMessage(user, roomId, payload);
            case "TYPING" -> handleTyping(user, roomId, payload);
            case "READ_RECEIPT" -> handleReadReceipt(user, roomId, payload);
            case "PING" -> redisPresenceService.touchPresence(user.getUsername());
            default -> log.warn("Không hỗ trợ loại inbound event: {}", type);
        }
    }

    private void handleMessage(User user, Long roomId, JsonNode payload) {
        if (roomId == null) {
            return;
        }
        String rawType = payload.path("type").asText("TEXT");
        MessageTypeEnum msgType = MessageTypeEnum.valueOf(rawType.trim().toUpperCase());
        String content = payload.hasNonNull("content") ? payload.path("content").asText() : null;
        Long replyToId = payload.hasNonNull("replyToId") ? payload.path("replyToId").asLong() : null;

        MessageCreateRequest request = MessageCreateRequest.builder()
                .roomId(roomId)
                .type(msgType)
                .content(content)
                .replyToId(replyToId)
                .build();

        runAsUser(user, () -> {
            messageCreateService.create(request);
            redisPresenceService.syncRoomMembers(roomId);
        });
    }

    private void handleTyping(User user, Long roomId, JsonNode payload) {
        if (roomId == null) {
            return;
        }
        baseRoomService.validateMemberInRoom(roomId, user.getId());
        boolean isTyping = payload.path("typing").asBoolean(false);
        TypingEventPayload eventPayload = new TypingEventPayload(roomId, user.getId(), user.getName());
        messageRealtimeHelper.sendTypingStatus(roomId, isTyping, eventPayload);
    }

    private void handleReadReceipt(User user, Long roomId, JsonNode payload) {
        if (roomId == null || !payload.hasNonNull("lastReadMessageId")) {
            return;
        }
        long lastReadMessageId = payload.path("lastReadMessageId").asLong();
        RoomUpdateLastMsgDtRequest request = RoomUpdateLastMsgDtRequest.builder()
                .roomId(roomId)
                .userId(user.getId())
                .lastReadMessageId(lastReadMessageId)
                .build();

        runAsUser(user, () -> roomUpdateLastMsgDtService.update(request));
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

    private void ack(String streamKey, String group, MapRecord<String, String, String> record) {
        stringRedisTemplate.opsForStream().acknowledge(streamKey, group, record.getId());
    }
}
