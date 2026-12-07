package com.dienxoaychieu.chat.modules.notification.application;

import com.dienxoaychieu.chat.modules.notification.api.NotificationMapper;
import com.dienxoaychieu.chat.modules.notification.api.dto.NotificationResponse;
import com.dienxoaychieu.chat.modules.notification.domain.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.NotificationRecipient;
import com.dienxoaychieu.chat.modules.notification.domain.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.notification.domain.NotificationRepository;
import com.dienxoaychieu.chat.modules.notification.domain.NotificationStatusEnum;
import com.dienxoaychieu.chat.modules.notification.domain.NotificationTargetEnum;
import com.dienxoaychieu.chat.modules.notification.domain.NotificationTypeEnum;
import com.dienxoaychieu.chat.modules.user.domain.User;
import com.dienxoaychieu.chat.shared.realtime.events.NotificationRealtimeEvents;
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
