package com.dienxoaychieu.chat.modules.user.handlers.room;

import com.dienxoaychieu.chat.core.broker.inbound.InboundBrokerEvent;
import com.dienxoaychieu.chat.core.broker.inbound.InboundEventType;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomUpdateLastMsgDtRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

// Lắng nghe sự kiện đã đọc tin nhắn từ gateway để cập nhật mốc tin nhắn đã đọc của thành viên
@Component
@RequiredArgsConstructor
public class InboundReadReceiptHandler {

    private final IUpdate<RoomMemberResponse, RoomUpdateLastMsgDtRequest> roomUpdateLastMsgDtService;

    @EventListener
    public void handle(InboundBrokerEvent brokerEvent) {
        if (!brokerEvent.is(InboundEventType.READ_RECEIPT)) {
            return;
        }
        Long roomId = brokerEvent.roomId();
        JsonNode data = brokerEvent.data();
        if (roomId == null || data == null || !data.hasNonNull("lastReadMessageId")) {
            return;
        }
        long lastReadMessageId = data.path("lastReadMessageId").asLong();
        RoomUpdateLastMsgDtRequest request = RoomUpdateLastMsgDtRequest.builder()
                .roomId(roomId)
                .userId(brokerEvent.user().getId())
                .lastReadMessageId(lastReadMessageId)
                .build();

        roomUpdateLastMsgDtService.update(request);
    }
}
