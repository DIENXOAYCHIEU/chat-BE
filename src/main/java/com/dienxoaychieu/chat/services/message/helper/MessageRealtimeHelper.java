package com.dienxoaychieu.chat.services.message.helper;

import com.dienxoaychieu.chat.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.websocket.WebSocketDestinations;
import com.dienxoaychieu.chat.websocket.WebSocketEventPublisher;
import com.dienxoaychieu.chat.websocket.WebSocketEvents;
import com.dienxoaychieu.chat.websocket.WebSocketPayload;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MessageRealtimeHelper {

    private final WebSocketEventPublisher eventPublisher;

    public void sendNewMessage(Long roomId, MessageResponse message) {
        send(roomId, WebSocketEvents.NEW_MESSAGE, message);
    }

    public void sendDeletedMessage(Long roomId, MessageResponse message) {
        send(roomId, WebSocketEvents.MESSAGE_DELETED, message);
    }

    private void send(Long roomId, String event, MessageResponse message) {
        eventPublisher.broadcast(
                WebSocketDestinations.roomMessages(roomId),
                WebSocketPayload.of(event, message)
        );
    }
}
