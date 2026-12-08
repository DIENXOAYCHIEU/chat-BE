package com.dienxoaychieu.chat.modules.notification.application;

import com.dienxoaychieu.chat.modules.notification.api.dto.AdminNotificationResponse;
import com.dienxoaychieu.chat.infrastructure.realtime.transport.BaseRealtimeService;
import java.util.Collection;
import org.springframework.stereotype.Component;

// Phát sự kiện realtime khi quản trị viên gửi hoặc thu hồi thông báo
@Component
public class AdminNotificationRealtimeHelper extends BaseNotificationRealtimeService<AdminNotificationResponse> {

    public AdminNotificationRealtimeHelper(BaseRealtimeService baseRealtimeService) {
        super(baseRealtimeService);
    }

    public void sendBroadcastToUsers(Collection<String> usernames, AdminNotificationResponse notification) {
        sendToUsers(usernames, notification);
    }

    public void sendBroadcastToAll(AdminNotificationResponse notification) {
        sendToAll(notification);
    }
}
