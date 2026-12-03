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

    // Gửi thông báo mới realtime tới một người dùng cụ thể
    @Override
    public void sendToUser(String username, N notification) {
        sendToUser(username, RealtimeEvents.NEW_NOTIFICATION, notification);
    }

    // Gửi thông báo realtime tới một người dùng kèm tên sự kiện tùy chỉnh
    @Override
    public void sendToUser(String username, String event, N notification) {
        baseRealtimeService.sendToUser(username, RealtimeDestinations.USER_NOTIFICATIONS, event, notification);
    }

    // Gửi thông báo mới realtime tới danh sách nhiều người dùng
    @Override
    public void sendToUsers(Collection<String> usernames, N notification) {
        baseRealtimeService.sendToUsers(
                usernames,
                RealtimeDestinations.USER_NOTIFICATIONS,
                RealtimeEvents.NEW_NOTIFICATION,
                notification
        );
    }

    // Phát thông báo toàn cục (broadcast) tới tất cả người dùng đang trực tuyến
    @Override
    public void sendToAll(N notification) {
        baseRealtimeService.broadcast(
                RealtimeDestinations.GLOBAL_NOTIFICATIONS,
                RealtimeEvents.NEW_NOTIFICATION,
                notification
        );
    }

    // Đồng bộ trạng thái đã đọc tất cả thông báo và cập nhật lại số lượng chưa đọc
    @Override
    public void sendReadAll(String username, Object unreadCountPayload) {
        baseRealtimeService.sendToUser(
                username,
                RealtimeDestinations.USER_NOTIFICATIONS,
                RealtimeEvents.NOTIFICATIONS_READ_ALL,
                unreadCountPayload
        );
    }

    // Đồng bộ trạng thái đã đọc toàn bộ thông báo tin nhắn của một phòng chat
    @Override
    public void sendRoomMessagesRead(String username, Long roomId) {
        baseRealtimeService.sendToUser(
                username,
                RealtimeDestinations.USER_NOTIFICATIONS,
                RealtimeEvents.ROOM_MESSAGE_NOTIFICATIONS_READ,
                roomId
        );
    }

    // Gửi sự kiện thu hồi/xóa thông báo tới một người dùng
    @Override
    public void sendNotificationDeleted(String username, Object payload) {
        baseRealtimeService.sendToUser(
                username,
                RealtimeDestinations.USER_NOTIFICATIONS,
                RealtimeEvents.NOTIFICATION_DELETED,
                payload
        );
    }

    // Gửi sự kiện thu hồi/xóa thông báo tới danh sách nhiều người dùng
    @Override
    public void sendNotificationDeletedToUsers(Collection<String> usernames, Object payload) {
        baseRealtimeService.sendToUsers(
                usernames,
                RealtimeDestinations.USER_NOTIFICATIONS,
                RealtimeEvents.NOTIFICATION_DELETED,
                payload
        );
    }

    // Phát sự kiện thu hồi/xóa thông báo toàn cục tới tất cả người dùng
    @Override
    public void sendNotificationDeletedToAll(Object payload) {
        baseRealtimeService.broadcast(
                RealtimeDestinations.GLOBAL_NOTIFICATIONS,
                RealtimeEvents.NOTIFICATION_DELETED,
                payload
        );
    }
}
