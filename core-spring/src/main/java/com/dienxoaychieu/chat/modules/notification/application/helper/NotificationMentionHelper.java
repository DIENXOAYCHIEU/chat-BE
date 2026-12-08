package com.dienxoaychieu.chat.modules.notification.application.helper;

import com.dienxoaychieu.chat.modules.notification.api.mapper.NotificationMapper;
import com.dienxoaychieu.chat.modules.notification.api.dto.response.NotificationResponse;
import com.dienxoaychieu.chat.modules.notification.domain.entity.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.entity.NotificationRecipient;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRepository;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.infrastructure.realtime.events.NotificationRealtimeEvents;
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
