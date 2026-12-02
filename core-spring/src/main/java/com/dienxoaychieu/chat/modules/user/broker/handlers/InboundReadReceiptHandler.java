package com.dienxoaychieu.chat.modules.user.broker.handlers;

import com.dienxoaychieu.chat.common.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.broker.BrokerConstants;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IInboundEventHandler;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomUpdateLastMsgDtRequest;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tools.jackson.databind.JsonNode;

@Component
@RequiredArgsConstructor
public class InboundReadReceiptHandler implements IInboundEventHandler {

    private final IUpdate<RoomMemberResponse, RoomUpdateLastMsgDtRequest> roomUpdateLastMsgDtService;

    @Override
    public Set<String> supportedEvents() {
        return Set.of(BrokerConstants.EVENT_READ_RECEIPT);
    }

    @Override
    public void handle(User user, Long roomId, String event, JsonNode data) {
        if (roomId == null || data == null || !data.hasNonNull("lastReadMessageId")) {
            return;
        }
        long lastReadMessageId = data.path("lastReadMessageId").asLong();
        RoomUpdateLastMsgDtRequest request = RoomUpdateLastMsgDtRequest.builder()
                .roomId(roomId)
                .userId(user.getId())
                .lastReadMessageId(lastReadMessageId)
                .build();

        roomUpdateLastMsgDtService.update(request);
    }
}
