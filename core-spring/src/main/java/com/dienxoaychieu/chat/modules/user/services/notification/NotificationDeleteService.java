package com.dienxoaychieu.chat.modules.user.services.notification;

import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.common.interfaces.IDelete;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.modules.user.mappers.NotificationMapper;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.user.services.notification.helper.NotificationRealtimeHelper;
import com.dienxoaychieu.chat.modules.user.services.notification.helper.NotificationStateHelper;
import com.dienxoaychieu.chat.core.websocket.WebSocketEvents;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("notificationDeleteService")
@RequiredArgsConstructor
public class NotificationDeleteService implements IDelete<Void, Long> {

    private final NotificationRecipientRepository recipientRepository;
    private final IBaseUserService userQueryService;
    private final NotificationStateHelper stateHelper;
    private final NotificationMapper notificationMapper;
    private final NotificationRealtimeHelper realtimeHelper;

    @Override
    @Transactional
    public Void delete(Long notificationId) {
        User currentUser = userQueryService.getCurrentUser();
        Notification notification = stateHelper.findNotificationOrThrow(notificationId);
        NotificationRecipient state = stateHelper.getOrCreateRecipientState(notification, currentUser);

        state.setDeleted(true);
        state.setRead(true);
        if (state.getReadAt() == null) {
            state.setReadAt(LocalDateTime.now());
        }
        recipientRepository.save(state);
        realtimeHelper.sendToUser(
                currentUser.getUsername(),
                WebSocketEvents.NOTIFICATION_DELETED,
                notificationMapper.toNotificationResponse(notification, state)
        );
        return null;
    }
}
