package com.dienxoaychieu.chat.services.notification.helper;

import com.dienxoaychieu.chat.common.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.entities.Notification;
import com.dienxoaychieu.chat.entities.NotificationRecipient;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.repositories.NotificationRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class NotificationMessageHelper {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;

    @Transactional
    public void notifyNewMessage(User sender, Long roomId, String roomName, String previewContent, List<User> recipients) {
        String title = (roomName != null && !roomName.isBlank()) ? roomName : sender.getName();
        String content = sender.getName() + ": " + previewContent;

        for (User recipient : recipients) {
            if (recipient.getId().equals(sender.getId())) {
                continue;
            }

            Notification existing = notificationRepository
                    .findUnreadMessageNotificationByRoom(recipient.getId(), NotificationTypeEnum.NEW_MESSAGE, roomId)
                    .orElse(null);

            if (existing != null) {
                existing.setSender(sender);
                existing.setTitle(title);
                existing.setContent(content);
                notificationRepository.save(existing);
            } else {
                Notification newNoti = Notification.builder()
                        .sender(sender)
                        .targetType(NotificationTargetEnum.SPECIFIC)
                        .type(NotificationTypeEnum.NEW_MESSAGE)
                        .status(NotificationStatusEnum.NONE)
                        .title(title)
                        .content(content)
                        .roomId(roomId)
                        .build();

                Notification saved = notificationRepository.save(newNoti);

                NotificationRecipient nr = NotificationRecipient.builder()
                        .notification(saved)
                        .recipient(recipient)
                        .build();
                recipientRepository.save(nr);
            }
        }
    }

    @Transactional
    public void markRoomMessagesAsRead(Long userId, Long roomId) {
        recipientRepository.markRoomMessageNotificationsAsRead(
                userId,
                NotificationTypeEnum.NEW_MESSAGE,
                roomId
        );
    }
}
