package com.dienxoaychieu.chat.modules.message.infrastructure;

import com.dienxoaychieu.chat.common.usecase.CreateUseCase;
import com.dienxoaychieu.chat.infrastructure.realtime.broker.InboundBrokerEvent;
import com.dienxoaychieu.chat.infrastructure.realtime.broker.InboundEventType;
import com.dienxoaychieu.chat.modules.message.api.dto.request.MessageCreateRequest;
import com.dienxoaychieu.chat.modules.message.api.dto.response.MessageResponse;
import com.dienxoaychieu.chat.modules.room.application.port.RoomMemberCachePort;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

// Lắng nghe và xử lý sự kiện gửi tin nhắn đến từ Go Realtime Gateway (đảm bảo idempotency qua clientMessageId)
@Component
@RequiredArgsConstructor
@Slf4j
public class InboundMessageHandler {

    private final CreateUseCase<MessageResponse, MessageCreateRequest> messageCreateService;
    private final RoomMemberCachePort roomMemberCachePort;
    private final ObjectMapper objectMapper;

    @EventListener
    public void handle(InboundBrokerEvent brokerEvent) {
        if (!brokerEvent.is(InboundEventType.MESSAGE)) {
            return;
        }
        Long roomId = brokerEvent.roomId();
        if (roomId == null || brokerEvent.data() == null) {
            return;
        }

        InboundMessagePayload payload = objectMapper.treeToValue(brokerEvent.data(), InboundMessagePayload.class);
        if (payload == null || !isValidUuid(payload.clientMessageId())) {
            log.warn("Bỏ qua tin nhắn inbound cho room {} vì thiếu hoặc sai định dạng clientMessageId (UUID)", roomId);
            return;
        }

        MessageCreateRequest request = MessageCreateRequest.builder()
                .roomId(roomId)
                .clientMessageId(payload.clientMessageId().trim())
                .type(payload.resolvedType())
                .content(payload.content())
                .replyToId(payload.replyToId())
                .mentionedUserIds(payload.safeMentionedUserIds())
                .build();

        messageCreateService.create(request);
        roomMemberCachePort.ensureRoomMembersCached(roomId);
    }

    private boolean isValidUuid(String value) {
        if (value == null || value.isBlank()) {
            return false;
        }
        try {
            UUID.fromString(value.trim());
            return true;
        } catch (IllegalArgumentException ex) {
            return false;
        }
    }
}
