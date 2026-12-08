package com.dienxoaychieu.chat.modules.notification.api.mapper;

import com.dienxoaychieu.chat.modules.notification.api.dto.response.NotificationResponse;
import com.dienxoaychieu.chat.modules.notification.domain.entity.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.entity.NotificationRecipient;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

// Chuyển đổi thực thể Notification và trạng thái người nhận sang DTO
@Component
@RequiredArgsConstructor
public class NotificationMapper {

    private final ModelMapper modelMapper;

    // Dùng khi đã có bản ghi NotificationRecipient (thông báo cá nhân SPECIFIC hoặc thông báo ALL đã từng tương tác)
    public NotificationResponse toNotificationResponse(Notification notification, NotificationRecipient recipientState) {
        if (notification == null) {
            return null;
        }

        NotificationResponse response = mapBaseNotification(notification);

        if (recipientState != null) {
            response.setIsRead(recipientState.isRead());
            response.setReadAt(recipientState.getReadAt());
        } else {
            response.setIsRead(false);
            response.setReadAt(null);
        }

        return response;
    }

    // Overload mặc định khi chưa có bản ghi trạng thái đọc (ví dụ: thông báo ALL mới của Admin)
    public NotificationResponse toNotificationResponse(Notification notification) {
        return toNotificationResponse(notification, null);
    }

    // Chuyển đổi danh sách phân trang Page<Notification> sang Page<NotificationResponse>
    public Page<NotificationResponse> toNotificationResponsePage(Page<Notification> notificationPage) {
        return notificationPage.map(this::toNotificationResponse);
    }

    // Ánh xạ các thông tin cơ bản của thông báo và thông tin người gửi (mặc định "Hệ thống" nếu sender null)
    private NotificationResponse mapBaseNotification(Notification notification) {
        NotificationResponse response = modelMapper.map(notification, NotificationResponse.class);

        User sender = notification.getSender();
        if (sender != null) {
            response.setSenderId(sender.getId());
            response.setSenderName(sender.getName());
            response.setSenderAvatar(sender.getAvatar());
        } else {
            response.setSenderId(null);
            response.setSenderName("Hệ thống");
            response.setSenderAvatar(null);
        }

        return response;
    }
}
