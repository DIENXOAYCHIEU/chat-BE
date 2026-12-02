package com.dienxoaychieu.chat.services.admin.notification.helper;

import com.dienxoaychieu.chat.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.websocket.WebSocketDestinations;
import com.dienxoaychieu.chat.websocket.WebSocketEventPublisher;
import com.dienxoaychieu.chat.websocket.WebSocketEvents;
import com.dienxoaychieu.chat.websocket.WebSocketPayload;
import java.util.Collection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminNotificationRealtimeHelper {

    private final WebSocketEventPublisher eventPublisher;

    public void sendBroadcastToUsers(Collection<String> usernames, NotificationResponse notification) {
        if (usernames == null || usernames.isEmpty()) {
            return;
        }
        eventPublisher.sendToUsers(
                usernames,
                WebSocketDestinations.USER_NOTIFICATIONS,
                WebSocketPayload.of(WebSocketEvents.NEW_NOTIFICATION, notification)
        );
    }

    public void sendBroadcastToAll(NotificationResponse notification) {
        eventPublisher.broadcast(
                WebSocketDestinations.GLOBAL_NOTIFICATIONS,
                WebSocketPayload.of(WebSocketEvents.NEW_NOTIFICATION, notification)
        );
    }

    public void sendNotificationDeletedToUsers(Collection<String> usernames, Long notificationId) {
        if (usernames == null || usernames.isEmpty()) {
            return;
        }
        eventPublisher.sendToUsers(
                usernames,
                WebSocketDestinations.USER_NOTIFICATIONS,
                WebSocketPayload.of(WebSocketEvents.NOTIFICATION_DELETED, notificationId)
        );
    }

    public void sendNotificationDeletedToAll(Long notificationId) {
        eventPublisher.broadcast(
                WebSocketDestinations.GLOBAL_NOTIFICATIONS,
                WebSocketPayload.of(WebSocketEvents.NOTIFICATION_DELETED, notificationId)
        );
    }
}
