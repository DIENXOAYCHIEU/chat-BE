package com.dienxoaychieu.chat.modules.admin.services.notification.helper;

import com.dienxoaychieu.chat.core.websocket.WebSocketDestinations;
import com.dienxoaychieu.chat.core.websocket.WebSocketEventPublisher;
import com.dienxoaychieu.chat.core.websocket.WebSocketEvents;
import com.dienxoaychieu.chat.core.websocket.WebSocketPayload;
import com.dienxoaychieu.chat.modules.admin.dtos.notification.AdminNotificationResponse;
import java.util.Collection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AdminNotificationRealtimeHelper {

    private final WebSocketEventPublisher eventPublisher;

    public void sendBroadcastToUsers(Collection<String> usernames, AdminNotificationResponse notification) {
        if (usernames == null || usernames.isEmpty()) {
            return;
        }
        eventPublisher.sendToUsers(
                usernames,
                WebSocketDestinations.USER_NOTIFICATIONS,
                WebSocketPayload.of(WebSocketEvents.NEW_NOTIFICATION, notification)
        );
    }

    public void sendBroadcastToAll(AdminNotificationResponse notification) {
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
