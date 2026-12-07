package com.dienxoaychieu.chat.modules.notification.application;

import com.dienxoaychieu.chat.modules.notification.api.NotificationMapper;
import com.dienxoaychieu.chat.modules.notification.domain.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.NotificationRecipient;
import com.dienxoaychieu.chat.modules.notification.domain.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.user.application.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.User;
import com.dienxoaychieu.chat.shared.realtime.events.NotificationRealtimeEvents;
import com.dienxoaychieu.chat.shared.web.interfaces.IDelete;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xóa một thông báo khỏi hộp thư cá nhân của người dùng
@Service("notificationDeleteService")
@RequiredArgsConstructor
public class NotificationDeleteService implements IDelete<Void, Long> {

    private final NotificationRecipientRepository recipientRepository;
    private final UserQueryService baseUserService;
    private final NotificationStateHelper stateHelper;
    private final NotificationMapper notificationMapper;
    private final NotificationRealtimeHelper realtimeHelper;

    // Xóa mềm thông báo phía người dùng hiện tại, đánh dấu đã đọc và phát sự kiện realtime
    @Override
    @Transactional
    public Void delete(Long notificationId) {
        User currentUser = baseUserService.getCurrentUser();
        Notification notification = stateHelper.findNotificationOrThrow(notificationId);
        NotificationRecipient state = stateHelper.getOrCreateRecipientState(notification, currentUser);

        LocalDateTime now = LocalDateTime.now();
        state.setDeletedAt(now);
        state.setRead(true);
        if (state.getReadAt() == null) {
            state.setReadAt(now);
        }

        recipientRepository.save(state);
        realtimeHelper.sendToUser(
                currentUser.getUsername(),
                NotificationRealtimeEvents.NOTIFICATION_DELETED,
                notificationMapper.toNotificationResponse(notification, state)
        );
        return null;
    }
}
