package com.dienxoaychieu.chat.modules.user.services.notification.helper;

import com.dienxoaychieu.chat.core.interfaces.IBaseRealtimeService;
import com.dienxoaychieu.chat.core.services.BaseNotificationRealtimeService;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationUnreadCountResponse;
import org.springframework.stereotype.Component;

@Component
public class NotificationRealtimeHelper extends BaseNotificationRealtimeService<NotificationResponse> {

    public NotificationRealtimeHelper(IBaseRealtimeService baseRealtimeService) {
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
