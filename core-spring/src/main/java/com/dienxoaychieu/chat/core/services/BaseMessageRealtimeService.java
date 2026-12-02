package com.dienxoaychieu.chat.core.services;

import com.dienxoaychieu.chat.core.interfaces.IBaseMessageRealtimeService;
import com.dienxoaychieu.chat.core.interfaces.IBaseRealtimeService;
import com.dienxoaychieu.chat.core.realtime.RealtimeDestinations;
import com.dienxoaychieu.chat.core.realtime.RealtimeEvents;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service("baseMessageRealtimeService")
@Primary
@RequiredArgsConstructor
public class BaseMessageRealtimeService<M, T> implements IBaseMessageRealtimeService<M, T> {

    private final IBaseRealtimeService baseRealtimeService;

    @Override
    public void sendNewMessage(Long roomId, M message) {
        sendToRoom(roomId, RealtimeEvents.NEW_MESSAGE, message);
    }

    @Override
    public void sendDeletedMessage(Long roomId, M message) {
        sendToRoom(roomId, RealtimeEvents.MESSAGE_DELETED, message);
    }

    @Override
    public void sendTypingStatus(Long roomId, boolean isTyping, T payload) {
        String event = isTyping ? RealtimeEvents.TYPING_START : RealtimeEvents.TYPING_STOP;
        sendToRoom(roomId, event, payload);
    }

    protected void sendToRoom(Long roomId, String event, Object data) {
        baseRealtimeService.broadcast(RealtimeDestinations.roomMessages(roomId), event, data);
    }
}
