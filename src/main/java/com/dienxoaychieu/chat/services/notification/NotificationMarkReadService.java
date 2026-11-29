package com.dienxoaychieu.chat.services.notification;

import com.dienxoaychieu.chat.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.entities.Notification;
import com.dienxoaychieu.chat.entities.NotificationRecipient;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.mappers.NotificationMapper;
import com.dienxoaychieu.chat.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.services.notification.helper.NotificationStateHelper;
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

    @Override
    @Transactional
    public NotificationResponse update(Long notificationId) {
        User currentUser = userQueryService.getCurrentUser();
        Notification notification = stateHelper.findNotificationOrThrow(notificationId);
        NotificationRecipient state = stateHelper.getOrCreateRecipientState(notification, currentUser);

        if (!state.isRead()) {
            state.setRead(true);
            state.setReadAt(LocalDateTime.now());
            state = recipientRepository.save(state);
        }

        return notificationMapper.toNotificationResponse(notification, state);
    }
}
