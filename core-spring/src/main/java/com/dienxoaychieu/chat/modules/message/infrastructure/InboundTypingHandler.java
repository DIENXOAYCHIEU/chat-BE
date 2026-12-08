package com.dienxoaychieu.chat.modules.message.infrastructure;

import com.dienxoaychieu.chat.modules.message.api.dto.response.TypingEventPayload;
import com.dienxoaychieu.chat.modules.message.application.helper.MessageRealtimeHelper;
import com.dienxoaychieu.chat.modules.room.application.service.RoomQueryService;
import com.dienxoaychieu.chat.infrastructure.realtime.broker.InboundBrokerEvent;
import com.dienxoaychieu.chat.infrastructure.realtime.broker.InboundEventType;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// Lắng nghe sự kiện bắt đầu/dừng gõ phím từ gateway và phát realtime tới phòng chat
@Component
@RequiredArgsConstructor
public class InboundTypingHandler {

    private final RoomQueryService baseRoomService;
    private final MessageRealtimeHelper messageRealtimeHelper;

    @EventListener
    public void handle(InboundBrokerEvent brokerEvent) {
        if (!brokerEvent.is(InboundEventType.TYPING_START)
                && !brokerEvent.is(InboundEventType.TYPING_STOP)) {
            return;
        }
        Long roomId = brokerEvent.roomId();
        if (roomId == null) {
            return;
        }
        baseRoomService.validateMemberInRoom(roomId, brokerEvent.userId());
        boolean isTyping = brokerEvent.is(InboundEventType.TYPING_START);

        TypingEventPayload eventPayload = new TypingEventPayload(roomId, brokerEvent.userId(), brokerEvent.displayName());
        messageRealtimeHelper.sendTypingStatus(roomId, isTyping, eventPayload);
    }
}
