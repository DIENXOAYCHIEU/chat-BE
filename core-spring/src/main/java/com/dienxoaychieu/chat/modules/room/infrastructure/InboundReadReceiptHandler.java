package com.dienxoaychieu.chat.modules.room.infrastructure;

import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateLastMsgDtRequest;
import com.dienxoaychieu.chat.infrastructure.realtime.broker.InboundBrokerEvent;
import com.dienxoaychieu.chat.infrastructure.realtime.broker.InboundEventType;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

// Lắng nghe sự kiện đã đọc tin nhắn từ gateway để cập nhật mốc tin nhắn đã đọc của thành viên
@Component
@RequiredArgsConstructor
public class InboundReadReceiptHandler {

    private final UpdateUseCase<RoomMemberResponse, RoomUpdateLastMsgDtRequest> roomUpdateLastMsgDtService;
    private final ObjectMapper objectMapper;

    @EventListener
    public void handle(InboundBrokerEvent brokerEvent) {
        if (!brokerEvent.is(InboundEventType.READ_RECEIPT)) {
            return;
        }
        Long roomId = brokerEvent.roomId();
        if (roomId == null || brokerEvent.data() == null) {
            return;
        }

        InboundReadReceiptPayload payload = objectMapper.treeToValue(brokerEvent.data(), InboundReadReceiptPayload.class);
        if (payload == null || payload.lastReadMessageId() == null) {
            return;
        }

        RoomUpdateLastMsgDtRequest request = RoomUpdateLastMsgDtRequest.builder()
                .roomId(roomId)
                .userId(brokerEvent.userId())
                .lastReadMessageId(payload.lastReadMessageId())
                .build();

        roomUpdateLastMsgDtService.update(request);
    }
}
