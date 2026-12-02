package com.dienxoaychieu.chat.modules.user.services.notification;

import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.common.interfaces.IUpdate;
import com.dienxoaychieu.chat.modules.user.mappers.NotificationMapper;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.user.services.notification.helper.NotificationRealtimeHelper;
import com.dienxoaychieu.chat.modules.user.services.notification.helper.NotificationStateHelper;
import com.dienxoaychieu.chat.core.websocket.WebSocketEvents;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("notificationMarkReadService")
@RequiredArgsConstructor
public class NotificationMarkReadService implements IUpdate<NotificationResponse, Long> {

    private final NotificationRecipientRepository recipientRepository;
    private final IBaseUserService userQueryService;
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
