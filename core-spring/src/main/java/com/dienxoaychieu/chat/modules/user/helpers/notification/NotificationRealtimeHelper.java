package com.dienxoaychieu.chat.modules.user.helpers.notification;

import com.dienxoaychieu.chat.core.services.realtime.BaseRealtimeService;
import com.dienxoaychieu.chat.core.services.notification.BaseNotificationRealtimeService;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationUnreadCountResponse;
import org.springframework.stereotype.Component;

// Phát sự kiện realtime thông báo cá nhân tới người dùng
@Component
public class NotificationRealtimeHelper extends BaseNotificationRealtimeService<NotificationResponse> {

    public NotificationRealtimeHelper(BaseRealtimeService baseRealtimeService) {
        super(baseRealtimeService);
    }

    // Gửi sự kiện đã đọc tất cả thông báo kèm payload đặt lại số lượng chưa đọc về 0
    public void sendReadAll(String username) {
        NotificationUnreadCountResponse unreadCount = NotificationUnreadCountResponse.builder()
                .unreadCount(0L)
                .build();
        super.sendReadAll(username, unreadCount);
    }
}
