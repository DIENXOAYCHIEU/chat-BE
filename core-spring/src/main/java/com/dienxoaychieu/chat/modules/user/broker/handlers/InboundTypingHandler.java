package com.dienxoaychieu.chat.modules.user.broker.handlers;

import com.dienxoaychieu.chat.core.broker.BrokerConstants;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IBaseRoomService;
import com.dienxoaychieu.chat.core.interfaces.IInboundEventHandler;
import com.dienxoaychieu.chat.modules.user.dtos.message.TypingEventPayload;
import com.dienxoaychieu.chat.modules.user.services.message.helper.MessageRealtimeHelper;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

@Component
@RequiredArgsConstructor
public class InboundTypingHandler implements IInboundEventHandler {

    private final IBaseRoomService baseRoomService;
    private final MessageRealtimeHelper messageRealtimeHelper;

    @Override
    public Set<String> supportedEvents() {
        return Set.of(BrokerConstants.EVENT_TYPING_START, BrokerConstants.EVENT_TYPING_STOP);
    }

    @Override
    public void handle(User user, Long roomId, String event, JsonNode data) {
        if (roomId == null) {
            return;
        }
        baseRoomService.validateMemberInRoom(roomId, user.getId());
        boolean isTyping = BrokerConstants.EVENT_TYPING_START.equals(event);

        TypingEventPayload eventPayload = new TypingEventPayload(roomId, user.getId(), user.getName());
        messageRealtimeHelper.sendTypingStatus(roomId, isTyping, eventPayload);
    }
}
