package com.dienxoaychieu.chat.modules.user.services.notification;

import com.dienxoaychieu.chat.common.interfaces.IDelete;
import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.realtime.RealtimeEvents;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.user.mappers.NotificationMapper;
import com.dienxoaychieu.chat.modules.user.services.notification.helper.NotificationRealtimeHelper;
import com.dienxoaychieu.chat.modules.user.services.notification.helper.NotificationStateHelper;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("notificationDeleteService")
@RequiredArgsConstructor
public class NotificationDeleteService implements IDelete<Void, Long> {

    private final NotificationRecipientRepository recipientRepository;
    private final IBaseUserService baseUserService;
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
                RealtimeEvents.NOTIFICATION_DELETED,
                notificationMapper.toNotificationResponse(notification, state)
        );
        return null;
    }
}
