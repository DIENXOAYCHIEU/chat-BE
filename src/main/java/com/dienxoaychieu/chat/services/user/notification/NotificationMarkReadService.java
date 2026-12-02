package com.dienxoaychieu.chat.services.user.notification;

import com.dienxoaychieu.chat.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.entities.Notification;
import com.dienxoaychieu.chat.entities.NotificationRecipient;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.mappers.user.NotificationMapper;
import com.dienxoaychieu.chat.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.services.user.notification.helper.NotificationRealtimeHelper;
import com.dienxoaychieu.chat.services.user.notification.helper.NotificationStateHelper;
import com.dienxoaychieu.chat.websocket.WebSocketEvents;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("notificationMarkReadService")
@RequiredArgsConstructor
public class NotificationMarkReadService implements IUpdate<NotificationResponse, Long> {

    private final NotificationRecipientRepository recipientRepository;
    private final IQueryUser userQueryService;
    private final NotificationMapper notificationMapper;
    private final NotificationStateHelper stateHelper;
    private final NotificationRealtimeHelper realtimeHelper;

    @Override
    @Transactional
    public NotificationResponse update(Long notificationId) {
        User currentUser = userQueryService.getCurrentUser();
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
            realtimeHelper.sendToUser(currentUser.getUsername(), WebSocketEvents.NOTIFICATION_READ, response);
        }
        return response;
    }
}
