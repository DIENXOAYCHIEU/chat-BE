package com.dienxoaychieu.chat.modules.user.handlers.message;

import com.dienxoaychieu.chat.core.broker.BrokerConstants;
import com.dienxoaychieu.chat.core.broker.InboundBrokerEvent;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.modules.user.dtos.message.TypingEventPayload;
import com.dienxoaychieu.chat.modules.user.helpers.message.MessageRealtimeHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// Lắng nghe sự kiện bắt đầu/dừng gõ phím từ gateway và phát realtime tới phòng chat
@Component
@RequiredArgsConstructor
public class InboundTypingHandler {

    private final BaseRoomService baseRoomService;
    private final MessageRealtimeHelper messageRealtimeHelper;

    @EventListener
    public void handle(InboundBrokerEvent brokerEvent) {
        String event = brokerEvent.event();
        if (!BrokerConstants.EVENT_TYPING_START.equals(event)
                && !BrokerConstants.EVENT_TYPING_STOP.equals(event)) {
            return;
        }
        Long roomId = brokerEvent.roomId();
        if (roomId == null) {
            return;
        }
        User user = brokerEvent.user();
        baseRoomService.validateMemberInRoom(roomId, user.getId());
        boolean isTyping = BrokerConstants.EVENT_TYPING_START.equals(event);

        TypingEventPayload eventPayload = new TypingEventPayload(roomId, user.getId(), user.getName());
        messageRealtimeHelper.sendTypingStatus(roomId, isTyping, eventPayload);
    }
}
