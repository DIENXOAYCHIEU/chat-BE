package com.dienxoaychieu.chat.core.interfaces;

import java.util.Collection;

public interface IBaseNotificationRealtimeService<N> {

    void sendToUser(String username, N notification);

    void sendToUser(String username, String event, N notification);

    void sendToUsers(Collection<String> usernames, N notification);

    void sendToAll(N notification);

    void sendReadAll(String username, Object unreadCountPayload);

    void sendRoomMessagesRead(String username, Long roomId);

    void sendNotificationDeleted(String username, Object payload);

    void sendNotificationDeletedToUsers(Collection<String> usernames, Object payload);

    void sendNotificationDeletedToAll(Object payload);
}
