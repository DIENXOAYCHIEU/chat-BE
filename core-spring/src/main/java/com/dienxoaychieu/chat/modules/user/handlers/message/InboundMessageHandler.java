package com.dienxoaychieu.chat.modules.user.handlers.message;

import com.dienxoaychieu.chat.core.broker.inbound.InboundBrokerEvent;
import com.dienxoaychieu.chat.core.broker.inbound.InboundEventType;
import com.dienxoaychieu.chat.core.broker.room.RoomMemberCacheService;
import com.dienxoaychieu.chat.core.enums.MessageTypeEnum;
import com.dienxoaychieu.chat.core.interfaces.ICreate;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageCreateRequest;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

// Lắng nghe và xử lý sự kiện gửi tin nhắn đến từ Go Realtime Gateway
@Component
@RequiredArgsConstructor
public class InboundMessageHandler {

    private final ICreate<MessageResponse, MessageCreateRequest> messageCreateService;
    private final RoomMemberCacheService roomMemberCacheService;

    @EventListener
    public void handle(InboundBrokerEvent brokerEvent) {
        if (!brokerEvent.is(InboundEventType.MESSAGE)) {
            return;
        }
        Long roomId = brokerEvent.roomId();
        JsonNode data = brokerEvent.data();
        if (roomId == null || data == null) {
            return;
        }
        String rawType = data.path("type").asText("TEXT");
        MessageTypeEnum msgType = MessageTypeEnum.valueOf(rawType.trim().toUpperCase());
        String content = data.hasNonNull("content") ? data.path("content").asText() : null;
        Long replyToId = data.hasNonNull("replyToId") ? data.path("replyToId").asLong() : null;
        List<Long> mentionedUserIds = parseMentionedUserIds(data.get("mentionedUserIds"));

        MessageCreateRequest request = MessageCreateRequest.builder()
                .roomId(roomId)
                .type(msgType)
                .content(content)
                .replyToId(replyToId)
                .mentionedUserIds(mentionedUserIds)
                .build();

        messageCreateService.create(request);
        roomMemberCacheService.syncRoomMembers(roomId);
    }

    private List<Long> parseMentionedUserIds(JsonNode node) {
        if (node == null || !node.isArray()) {
            return List.of();
        }
        List<Long> result = new ArrayList<>();
        for (JsonNode item : node) {
            if (item != null && item.isNumber()) {
                result.add(item.asLong());
            }
        }
        return result;
    }
}
