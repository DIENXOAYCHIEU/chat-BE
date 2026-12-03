package com.dienxoaychieu.chat.modules.user.interfaces;

import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationUnreadCountResponse;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IQueryNotification {

    // Lấy danh sách tất cả thông báo của người dùng hiện tại (cá nhân + toàn cục) có phân trang
    Page<NotificationResponse> getMyNotifications(Pageable pageable);

    // Lọc danh sách thông báo của người dùng hiện tại theo loại thông báo (NotificationTypeEnum)
    Page<NotificationResponse> getMyNotificationsByType(NotificationTypeEnum type, Pageable pageable);

    // Lấy danh sách ID người nhận mà người dùng hiện tại đã gửi lời mời kết bạn và đang chờ phản hồi
    List<Long> getSentPendingFriendRequestIds();

    // Đếm tổng số thông báo chưa đọc của người dùng hiện tại
    NotificationUnreadCountResponse getUnreadCount();

    // Tìm bản ghi lời mời kết bạn đang chờ xử lý giữa người gửi và người nhận
    NotificationRecipient getPendingFriendRequest(Long senderId, Long recipientId);
}
