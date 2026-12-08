package com.dienxoaychieu.chat.modules.notification.application.service;

import com.dienxoaychieu.chat.infrastructure.realtime.events.NotificationRealtimeEvents;
import com.dienxoaychieu.chat.infrastructure.realtime.transport.BaseRealtimeService;
import com.dienxoaychieu.chat.infrastructure.realtime.transport.RealtimeDestinations;
import java.util.Collection;
import lombok.RequiredArgsConstructor;

// Lớp nền tảng dùng chung để phát các sự kiện realtime liên quan tới thông báo
@RequiredArgsConstructor
public abstract class BaseNotificationRealtimeService<N> {

    private final BaseRealtimeService baseRealtimeService;

    // Gửi thông báo mới realtime tới một người dùng cụ thể
    public void sendToUser(String username, N notification) {
        sendToUser(username, NotificationRealtimeEvents.NEW_NOTIFICATION, notification);
    }

    // Gửi thông báo realtime tới một người dùng kèm tên sự kiện tùy chỉnh
    public void sendToUser(String username, String event, N notification) {
        baseRealtimeService.sendToUser(username, RealtimeDestinations.USER_NOTIFICATIONS, event, notification);
    }

    // Gửi thông báo mới realtime tới danh sách nhiều người dùng
    public void sendToUsers(Collection<String> usernames, N notification) {
        baseRealtimeService.sendToUsers(
                usernames,
                RealtimeDestinations.USER_NOTIFICATIONS,
                NotificationRealtimeEvents.NEW_NOTIFICATION,
                notification
        );
    }

    // Phát thông báo toàn cục (broadcast) tới tất cả người dùng đang trực tuyến
    public void sendToAll(N notification) {
        baseRealtimeService.broadcast(
                RealtimeDestinations.GLOBAL_NOTIFICATIONS,
                NotificationRealtimeEvents.NEW_NOTIFICATION,
                notification
        );
    }

    // Đồng bộ trạng thái đã đọc tất cả thông báo và cập nhật lại số lượng chưa đọc
    public void sendReadAll(String username, Object unreadCountPayload) {
        baseRealtimeService.sendToUser(
                username,
                RealtimeDestinations.USER_NOTIFICATIONS,
                NotificationRealtimeEvents.NOTIFICATIONS_READ_ALL,
                unreadCountPayload
        );
    }

    // Đồng bộ trạng thái đã đọc toàn bộ thông báo tin nhắn của một phòng chat
    public void sendRoomMessagesRead(String username, Long roomId) {
        baseRealtimeService.sendToUser(
                username,
                RealtimeDestinations.USER_NOTIFICATIONS,
                NotificationRealtimeEvents.ROOM_MESSAGE_NOTIFICATIONS_READ,
                roomId
        );
    }

    // Gửi sự kiện thu hồi/xóa thông báo tới một người dùng
    public void sendNotificationDeleted(String username, Object payload) {
        baseRealtimeService.sendToUser(
                username,
                RealtimeDestinations.USER_NOTIFICATIONS,
                NotificationRealtimeEvents.NOTIFICATION_DELETED,
                payload
        );
    }

    // Gửi sự kiện thu hồi/xóa thông báo tới danh sách nhiều người dùng
    public void sendNotificationDeletedToUsers(Collection<String> usernames, Object payload) {
        baseRealtimeService.sendToUsers(
                usernames,
                RealtimeDestinations.USER_NOTIFICATIONS,
                NotificationRealtimeEvents.NOTIFICATION_DELETED,
                payload
        );
    }

    // Phát sự kiện thu hồi/xóa thông báo toàn cục tới tất cả người dùng
    public void sendNotificationDeletedToAll(Object payload) {
        baseRealtimeService.broadcast(
                RealtimeDestinations.GLOBAL_NOTIFICATIONS,
                NotificationRealtimeEvents.NOTIFICATION_DELETED,
                payload
        );
    }
}
