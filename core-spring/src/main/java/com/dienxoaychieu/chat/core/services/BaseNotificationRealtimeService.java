package com.dienxoaychieu.chat.core.services;

import com.dienxoaychieu.chat.core.interfaces.IBaseNotificationRealtimeService;
import com.dienxoaychieu.chat.core.interfaces.IBaseRealtimeService;
import com.dienxoaychieu.chat.core.realtime.RealtimeDestinations;
import com.dienxoaychieu.chat.core.realtime.RealtimeEvents;
import java.util.Collection;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

@Service("baseNotificationRealtimeService")
@Primary
@RequiredArgsConstructor
public class BaseNotificationRealtimeService<N> implements IBaseNotificationRealtimeService<N> {

    private final IBaseRealtimeService baseRealtimeService;

    @Override
    public void sendToUser(String username, N notification) {
        sendToUser(username, RealtimeEvents.NEW_NOTIFICATION, notification);
    }

    @Override
    public void sendToUser(String username, String event, N notification) {
        baseRealtimeService.sendToUser(username, RealtimeDestinations.USER_NOTIFICATIONS, event, notification);
    }

    @Override
    public void sendToUsers(Collection<String> usernames, N notification) {
        baseRealtimeService.sendToUsers(
                usernames,
                RealtimeDestinations.USER_NOTIFICATIONS,
                RealtimeEvents.NEW_NOTIFICATION,
                notification
        );
    }

    @Override
    public void sendToAll(N notification) {
        baseRealtimeService.broadcast(
                RealtimeDestinations.GLOBAL_NOTIFICATIONS,
                RealtimeEvents.NEW_NOTIFICATION,
                notification
        );
    }

    @Override
    public void sendReadAll(String username, Object unreadCountPayload) {
        baseRealtimeService.sendToUser(
                username,
                RealtimeDestinations.USER_NOTIFICATIONS,
                RealtimeEvents.NOTIFICATIONS_READ_ALL,
                unreadCountPayload
        );
    }

    @Override
    public void sendRoomMessagesRead(String username, Long roomId) {
        baseRealtimeService.sendToUser(
                username,
                RealtimeDestinations.USER_NOTIFICATIONS,
                RealtimeEvents.ROOM_MESSAGE_NOTIFICATIONS_READ,
                roomId
        );
    }

    @Override
    public void sendNotificationDeleted(String username, Object payload) {
        baseRealtimeService.sendToUser(
                username,
                RealtimeDestinations.USER_NOTIFICATIONS,
                RealtimeEvents.NOTIFICATION_DELETED,
                payload
        );
    }

    @Override
    public void sendNotificationDeletedToUsers(Collection<String> usernames, Object payload) {
        baseRealtimeService.sendToUsers(
                usernames,
                RealtimeDestinations.USER_NOTIFICATIONS,
                RealtimeEvents.NOTIFICATION_DELETED,
                payload
        );
    }

    @Override
    public void sendNotificationDeletedToAll(Object payload) {
        baseRealtimeService.broadcast(
                RealtimeDestinations.GLOBAL_NOTIFICATIONS,
                RealtimeEvents.NOTIFICATION_DELETED,
                payload
        );
    }
}
