package com.dienxoaychieu.chat.modules.user.helpers.notification;

import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.core.realtime.events.NotificationRealtimeEvents;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRepository;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.modules.user.mappers.NotificationMapper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Tạo và phát thông báo nhắc tên (@Mention) tới người được đề cập trong phòng chat
@Component
@RequiredArgsConstructor
public class NotificationMentionHelper {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final NotificationMapper notificationMapper;
    private final NotificationRealtimeHelper realtimeHelper;

    public void dispatchMentionNotifications(
            User sender,
            Long roomId,
            String title,
            String mentionContent,
            List<User> mentionedRecipients
    ) {
        if (mentionedRecipients == null || mentionedRecipients.isEmpty()) {
            return;
        }

        Notification mentionNotification = notificationRepository.save(
                Notification.builder()
                        .sender(sender)
                        .targetType(NotificationTargetEnum.SPECIFIC)
                        .type(NotificationTypeEnum.MENTION)
                        .status(NotificationStatusEnum.NONE)
                        .title(title)
                        .content(mentionContent)
                        .roomId(roomId)
                        .build()
        );

        List<NotificationRecipient> savedStates = recipientRepository.saveAll(
                mentionedRecipients.stream()
                        .map(user -> NotificationRecipient.builder()
                                .notification(mentionNotification)
                                .recipient(user)
                                .build())
                        .toList()
        );

        savedStates.forEach(state -> {
            NotificationResponse response = notificationMapper.toNotificationResponse(state.getNotification(), state);
            realtimeHelper.sendToUser(state.getRecipient().getUsername(), NotificationRealtimeEvents.NEW_NOTIFICATION, response);
        });
    }
}
