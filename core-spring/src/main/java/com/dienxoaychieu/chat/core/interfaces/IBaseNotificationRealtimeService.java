package com.dienxoaychieu.chat.core.interfaces;

import java.util.Collection;

public interface IBaseNotificationRealtimeService<N> {

    // Gửi thông báo realtime tới một người dùng cụ thể
    void sendToUser(String username, N notification);

    // Gửi thông báo realtime tới một người dùng kèm tên sự kiện (event) tùy chỉnh
    void sendToUser(String username, String event, N notification);

    // Gửi thông báo realtime tới danh sách nhiều người dùng
    void sendToUsers(Collection<String> usernames, N notification);

    // Phát thông báo broadcast realtime tới toàn bộ người dùng đang trực tuyến
    void sendToAll(N notification);

    // Đồng bộ trạng thái đã đọc tất cả thông báo và cập nhật lại số lượng chưa đọc
    void sendReadAll(String username, Object unreadCountPayload);

    // Đồng bộ trạng thái đã đọc toàn bộ thông báo tin nhắn của một phòng chat
    void sendRoomMessagesRead(String username, Long roomId);

    // Gửi sự kiện thu hồi/xóa thông báo tới một người dùng
    void sendNotificationDeleted(String username, Object payload);

    // Gửi sự kiện thu hồi/xóa thông báo tới danh sách người dùng
    void sendNotificationDeletedToUsers(Collection<String> usernames, Object payload);

    // Phát sự kiện thu hồi/xóa thông báo toàn cục tới tất cả người dùng
    void sendNotificationDeletedToAll(Object payload);
}
