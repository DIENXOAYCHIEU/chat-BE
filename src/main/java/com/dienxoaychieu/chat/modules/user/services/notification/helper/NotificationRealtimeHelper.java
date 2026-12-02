package com.dienxoaychieu.chat.modules.user.services.notification.helper;

import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationUnreadCountResponse;
import com.dienxoaychieu.chat.core.websocket.WebSocketDestinations;
import com.dienxoaychieu.chat.core.websocket.WebSocketEventPublisher;
import com.dienxoaychieu.chat.core.websocket.WebSocketEvents;
import com.dienxoaychieu.chat.core.websocket.WebSocketPayload;
import java.util.Collection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class NotificationRealtimeHelper {

    private final WebSocketEventPublisher eventPublisher;

    public void sendToUser(String username, NotificationResponse notification) {
        sendToUser(username, WebSocketEvents.NEW_NOTIFICATION, notification);
    }

    public void sendToUser(String username, String event, NotificationResponse notification) {
        eventPublisher.sendToUser(
                username,
                WebSocketDestinations.USER_NOTIFICATIONS,
                WebSocketPayload.of(event, notification)
        );
    }

    public void sendToUsers(Collection<String> usernames, NotificationResponse notification) {
        eventPublisher.sendToUsers(
                usernames,
                WebSocketDestinations.USER_NOTIFICATIONS,
                WebSocketPayload.of(WebSocketEvents.NEW_NOTIFICATION, notification)
        );
    }

    public void sendToAll(NotificationResponse notification) {
        eventPublisher.broadcast(
                WebSocketDestinations.GLOBAL_NOTIFICATIONS,
                WebSocketPayload.of(WebSocketEvents.NEW_NOTIFICATION, notification)
        );
    }

    public void sendReadAll(String username) {
        NotificationUnreadCountResponse unreadCount = NotificationUnreadCountResponse.builder()
                .unreadCount(0L)
                .build();
        eventPublisher.sendToUser(
                username,
                WebSocketDestinations.USER_NOTIFICATIONS,
                WebSocketPayload.of(WebSocketEvents.NOTIFICATIONS_READ_ALL, unreadCount)
        );
    }

    public void sendRoomMessagesRead(String username, Long roomId) {
        eventPublisher.sendToUser(
                username,
                WebSocketDestinations.USER_NOTIFICATIONS,
                WebSocketPayload.of(WebSocketEvents.ROOM_MESSAGE_NOTIFICATIONS_READ, roomId)
        );
    }

    public void sendNotificationDeleted(String username, NotificationResponse notification) {
        sendToUser(username, WebSocketEvents.NOTIFICATION_DELETED, notification);
    }
}
