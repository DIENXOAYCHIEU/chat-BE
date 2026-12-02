package com.dienxoaychieu.chat.modules.user.broker.handlers;

import com.dienxoaychieu.chat.common.enums.MessageTypeEnum;
import com.dienxoaychieu.chat.common.interfaces.ICreate;
import com.dienxoaychieu.chat.core.broker.BrokerConstants;
import com.dienxoaychieu.chat.core.broker.RedisPresenceService;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IInboundEventHandler;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageCreateRequest;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

@Component
@RequiredArgsConstructor
public class InboundMessageHandler implements IInboundEventHandler {

    private final ICreate<MessageResponse, MessageCreateRequest> messageCreateService;
    private final RedisPresenceService redisPresenceService;

    @Override
    public Set<String> supportedEvents() {
        return Set.of(BrokerConstants.EVENT_MESSAGE);
    }

    @Override
    public void handle(User user, Long roomId, String event, JsonNode data) {
        if (roomId == null || data == null) {
            return;
        }
        String rawType = data.path("type").asText("TEXT");
        MessageTypeEnum msgType = MessageTypeEnum.valueOf(rawType.trim().toUpperCase());
        String content = data.hasNonNull("content") ? data.path("content").asText() : null;
        Long replyToId = data.hasNonNull("replyToId") ? data.path("replyToId").asLong() : null;

        MessageCreateRequest request = MessageCreateRequest.builder()
                .roomId(roomId)
                .type(msgType)
                .content(content)
                .replyToId(replyToId)
                .build();

        messageCreateService.create(request);
        redisPresenceService.syncRoomMembers(roomId);
    }
}
