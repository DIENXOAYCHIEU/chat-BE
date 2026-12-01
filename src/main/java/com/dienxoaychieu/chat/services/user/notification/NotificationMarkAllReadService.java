package com.dienxoaychieu.chat.services.user.notification;

import com.dienxoaychieu.chat.common.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.entities.Notification;
import com.dienxoaychieu.chat.entities.NotificationRecipient;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.repositories.NotificationRepository;
import com.dienxoaychieu.chat.services.user.notification.helper.NotificationRealtimeHelper;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("notificationMarkAllReadService")
@RequiredArgsConstructor
public class NotificationMarkAllReadService implements IUpdate<Void, Void> {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final IQueryUser userQueryService;
    private final NotificationRealtimeHelper realtimeHelper;

    @Override
    @Transactional
    public Void update(Void request) {
        User currentUser = userQueryService.getCurrentUser();

        recipientRepository.markAllExistingAsRead(currentUser.getId());

        List<Notification> unreadGlobals = notificationRepository.findUnreadGlobalNotificationsForUser(
                currentUser.getId(),
                currentUser.getCreatedAt(),
                NotificationTargetEnum.ALL
        );

        if (!unreadGlobals.isEmpty()) {
            LocalDateTime now = LocalDateTime.now();
            List<NotificationRecipient> newReadStates = unreadGlobals.stream()
                    .map(noti -> NotificationRecipient.builder()
                            .notification(noti)
                            .recipient(currentUser)
                            .isRead(true)
                            .readAt(now)
                            .build())
                    .toList();
            recipientRepository.saveAll(newReadStates);
        }

        realtimeHelper.sendReadAll(currentUser.getUsername());
        return null;
    }
}
