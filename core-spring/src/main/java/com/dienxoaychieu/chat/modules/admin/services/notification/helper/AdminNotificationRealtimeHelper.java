package com.dienxoaychieu.chat.modules.admin.services.notification.helper;

import com.dienxoaychieu.chat.core.interfaces.IBaseRealtimeService;
import com.dienxoaychieu.chat.core.services.BaseNotificationRealtimeService;
import com.dienxoaychieu.chat.modules.admin.dtos.notification.AdminNotificationResponse;
import java.util.Collection;
import org.springframework.stereotype.Component;

@Component
public class AdminNotificationRealtimeHelper extends BaseNotificationRealtimeService<AdminNotificationResponse> {

    public AdminNotificationRealtimeHelper(IBaseRealtimeService baseRealtimeService) {
        super(baseRealtimeService);
    }

    public void sendBroadcastToUsers(Collection<String> usernames, AdminNotificationResponse notification) {
        sendToUsers(usernames, notification);
    }

    public void sendBroadcastToAll(AdminNotificationResponse notification) {
        sendToAll(notification);
    }
}
