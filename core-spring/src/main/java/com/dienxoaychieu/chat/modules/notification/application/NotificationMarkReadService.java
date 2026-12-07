package com.dienxoaychieu.chat.modules.notification.application;

import com.dienxoaychieu.chat.modules.notification.api.NotificationMapper;
import com.dienxoaychieu.chat.modules.notification.api.dto.NotificationResponse;
import com.dienxoaychieu.chat.modules.notification.domain.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.NotificationRecipient;
import com.dienxoaychieu.chat.modules.notification.domain.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.user.application.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.User;
import com.dienxoaychieu.chat.shared.realtime.events.NotificationRealtimeEvents;
import com.dienxoaychieu.chat.shared.web.interfaces.IUpdate;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Đánh dấu đã đọc một thông báo cụ thể
@Service("notificationMarkReadService")
@RequiredArgsConstructor
public class NotificationMarkReadService implements IUpdate<NotificationResponse, Long> {

    private final NotificationRecipientRepository recipientRepository;
    private final UserQueryService baseUserService;
    private final NotificationMapper notificationMapper;
    private final NotificationStateHelper stateHelper;
    private final NotificationRealtimeHelper realtimeHelper;

    // Đánh dấu một thông báo là đã đọc và phát sự kiện realtime nếu trạng thái thay đổi
    @Override
    @Transactional
    public NotificationResponse update(Long notificationId) {
        User currentUser = baseUserService.getCurrentUser();
        Notification notification = stateHelper.findNotificationOrThrow(notificationId);
        NotificationRecipient state = stateHelper.getOrCreateRecipientState(notification, currentUser);

        boolean statusChanged = false;
        if (!state.isRead()) {
            state.setRead(true);
            state.setReadAt(LocalDateTime.now());
            state = recipientRepository.save(state);
            statusChanged = true;
        }

        NotificationResponse response = notificationMapper.toNotificationResponse(notification, state);
        if (statusChanged) {
            realtimeHelper.sendToUser(currentUser.getUsername(), NotificationRealtimeEvents.NOTIFICATION_READ, response);
        }
        return response;
    }
}
