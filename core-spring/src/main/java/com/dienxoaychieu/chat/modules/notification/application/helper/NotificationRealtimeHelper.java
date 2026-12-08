package com.dienxoaychieu.chat.modules.notification.application.helper;

import com.dienxoaychieu.chat.modules.notification.api.dto.response.NotificationResponse;
import com.dienxoaychieu.chat.modules.notification.api.dto.response.NotificationUnreadCountResponse;
import com.dienxoaychieu.chat.infrastructure.realtime.transport.BaseRealtimeService;
import org.springframework.stereotype.Component;
import com.dienxoaychieu.chat.modules.notification.application.service.BaseNotificationRealtimeService;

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
