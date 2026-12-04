package com.dienxoaychieu.chat.modules.admin.helpers.notification;

import com.dienxoaychieu.chat.core.services.realtime.BaseRealtimeService;
import com.dienxoaychieu.chat.core.services.notification.BaseNotificationRealtimeService;
import com.dienxoaychieu.chat.modules.admin.dtos.notification.AdminNotificationResponse;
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
