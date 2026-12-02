package com.dienxoaychieu.chat.modules.user.services.message.helper;

import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.modules.user.dtos.message.TypingEventPayload;
import com.dienxoaychieu.chat.core.websocket.WebSocketDestinations;
import com.dienxoaychieu.chat.core.websocket.WebSocketEventPublisher;
import com.dienxoaychieu.chat.core.websocket.WebSocketEvents;
import com.dienxoaychieu.chat.core.websocket.WebSocketPayload;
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

    public void sendTypingStatus(Long roomId, boolean isTyping, TypingEventPayload payload) {
        String event = isTyping ? WebSocketEvents.TYPING_START : WebSocketEvents.TYPING_STOP;
        send(roomId, event, payload);
    }

    private <T> void send(Long roomId, String event, T data) {
        eventPublisher.broadcast(
                WebSocketDestinations.roomMessages(roomId),
                WebSocketPayload.of(event, data)
        );
    }
}
