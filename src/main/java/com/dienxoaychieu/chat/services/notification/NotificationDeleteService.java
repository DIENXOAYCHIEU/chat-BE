package com.dienxoaychieu.chat.services.notification;

import com.dienxoaychieu.chat.entities.Notification;
import com.dienxoaychieu.chat.entities.NotificationRecipient;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.interfaces.IDelete;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.services.notification.helper.NotificationStateHelper;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("notificationDeleteService")
@RequiredArgsConstructor
public class NotificationDeleteService implements IDelete<Void, Long> {

    private final NotificationRecipientRepository recipientRepository;
    private final IQueryUser userQueryService;
    private final NotificationStateHelper stateHelper;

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
        return null;
    }
}
