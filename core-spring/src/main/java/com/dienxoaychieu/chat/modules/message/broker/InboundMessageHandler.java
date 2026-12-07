package com.dienxoaychieu.chat.modules.message.broker;

import com.dienxoaychieu.chat.modules.message.api.dto.MessageCreateRequest;
import com.dienxoaychieu.chat.modules.message.api.dto.MessageResponse;
import com.dienxoaychieu.chat.modules.room.broker.RoomMemberCacheService;
import com.dienxoaychieu.chat.shared.realtime.broker.InboundBrokerEvent;
import com.dienxoaychieu.chat.shared.realtime.broker.InboundEventType;
import com.dienxoaychieu.chat.shared.web.interfaces.ICreate;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

// Lắng nghe và xử lý sự kiện gửi tin nhắn đến từ Go Realtime Gateway
@Component
@RequiredArgsConstructor
public class InboundMessageHandler {

    private final ICreate<MessageResponse, MessageCreateRequest> messageCreateService;
    private final RoomMemberCacheService roomMemberCacheService;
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
        if (payload == null) {
            return;
        }

        MessageCreateRequest request = MessageCreateRequest.builder()
                .roomId(roomId)
                .type(payload.resolvedType())
                .content(payload.content())
                .replyToId(payload.replyToId())
                .mentionedUserIds(payload.safeMentionedUserIds())
                .build();

        messageCreateService.create(request);
        roomMemberCacheService.syncRoomMembers(roomId);
    }
}
