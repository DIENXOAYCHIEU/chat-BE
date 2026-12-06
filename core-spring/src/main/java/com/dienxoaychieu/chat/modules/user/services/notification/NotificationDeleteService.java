package com.dienxoaychieu.chat.modules.user.services.notification;

import com.dienxoaychieu.chat.core.interfaces.IDelete;
import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.realtime.events.NotificationRealtimeEvents;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.user.mappers.NotificationMapper;
import com.dienxoaychieu.chat.modules.user.helpers.notification.NotificationRealtimeHelper;
import com.dienxoaychieu.chat.modules.user.helpers.notification.NotificationStateHelper;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xóa một thông báo khỏi hộp thư cá nhân của người dùng
@Service("notificationDeleteService")
@RequiredArgsConstructor
public class NotificationDeleteService implements IDelete<Void, Long> {

    private final NotificationRecipientRepository recipientRepository;
    private final BaseUserService baseUserService;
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
