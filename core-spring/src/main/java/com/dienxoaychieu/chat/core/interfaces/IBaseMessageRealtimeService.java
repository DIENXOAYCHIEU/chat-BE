package com.dienxoaychieu.chat.core.interfaces;

public interface IBaseMessageRealtimeService<M, T> {

    void sendNewMessage(Long roomId, M message);

    void sendDeletedMessage(Long roomId, M message);

    void sendTypingStatus(Long roomId, boolean isTyping, T payload);
}
