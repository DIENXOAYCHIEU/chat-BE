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
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.infrastructure.realtime.events.NotificationRealtimeEvents;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class NotificationMessageHelper {

    private static final int MAX_NOTIFICATION_CONTENT_LENGTH = 500;
    private static final List<NotificationTypeEnum> ROOM_MESSAGE_NOTIFICATION_TYPES = List.of(
            NotificationTypeEnum.NEW_MESSAGE,
            NotificationTypeEnum.MENTION
    );

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final NotificationMapper notificationMapper;
    private final NotificationRealtimeHelper realtimeHelper;
    private final NotificationMentionHelper notificationMentionHelper;

    @Transactional
    public void notifyNewMessage(
            User sender,
            Long roomId,
            String roomName,
            String previewContent,
            List<RoomDetail> roomDetails,
            Collection<Long> mentionedUserIds
    ) {
        if (roomDetails == null || roomDetails.isEmpty()) {
            return;
        }

        List<User> recipients = roomDetails.stream()
                .filter(detail -> detail.getUser() != null && !detail.getUser().getId().equals(sender.getId()))
                .filter(detail -> !detail.isNotificationsSilenced())
                .map(RoomDetail::getUser)
                .toList();
        if (recipients.isEmpty()) {
            return;
        }

        Set<Long> mentionSet = mentionedUserIds != null ? new HashSet<>(mentionedUserIds) : Collections.emptySet();
        String title = (roomName != null && !roomName.isBlank()) ? roomName : sender.getName();
        String safePreview = previewContent != null ? previewContent : "";

        Map<Boolean, List<User>> partitioned = recipients.stream()
                .collect(Collectors.partitioningBy(user -> mentionSet.contains(user.getId())));

        notificationMentionHelper.dispatchMentionNotifications(
                sender, roomId, title, truncate(sender.getName() + " đã nhắc đến bạn: " + safePreview), partitioned.get(true)
        );
        dispatchGroupedMessageNotifications(
                sender, roomId, title, truncate(sender.getName() + ": " + safePreview), partitioned.get(false)
        );
    }

    @Transactional
    public void markRoomMessagesAsRead(User user, Long roomId) {
        int updatedRows = recipientRepository.markRoomMessageNotificationsAsRead(
                user.getId(), ROOM_MESSAGE_NOTIFICATION_TYPES, roomId
        );
        if (updatedRows > 0) {
            realtimeHelper.sendRoomMessagesRead(user.getUsername(), roomId);
        }
    }

    private void dispatchGroupedMessageNotifications(
            User sender, Long roomId, String title, String content, List<User> recipients
    ) {
        if (recipients.isEmpty()) {
            return;
        }

        Map<Long, NotificationRecipient> unreadByRecipient = recipientRepository
                .findUnreadMessageStatesByRoom(
                        roomId, NotificationTypeEnum.NEW_MESSAGE, recipients.stream().map(User::getId).toList()
                )
                .stream()
                .collect(Collectors.toMap(s -> s.getRecipient().getId(), Function.identity(), (first, ignored) -> first));

        List<NotificationRecipient> updatedStates = new ArrayList<>();
        List<NotificationRecipient> newStates = new ArrayList<>();

        for (User recipient : recipients) {
            NotificationRecipient existingState = unreadByRecipient.get(recipient.getId());
            if (existingState != null) {
                Notification notification = existingState.getNotification();
                notification.setSender(sender);
                notification.setTitle(title);
                notification.setContent(content);
                updatedStates.add(existingState);
            } else {
                Notification newNoti = buildMessageNotification(sender, roomId, title, content);
                newStates.add(NotificationRecipient.builder().notification(newNoti).recipient(recipient).build());
            }
        }

        if (!updatedStates.isEmpty()) {
            notificationRepository.saveAll(updatedStates.stream().map(NotificationRecipient::getNotification).toList());
            updatedStates.forEach(state -> sendNotification(state, NotificationRealtimeEvents.NOTIFICATION_UPDATED));
        }

        if (!newStates.isEmpty()) {
            notificationRepository.saveAll(newStates.stream().map(NotificationRecipient::getNotification).toList());
            recipientRepository.saveAll(newStates).forEach(state -> sendNotification(state, NotificationRealtimeEvents.NEW_NOTIFICATION));
        }
    }

    private Notification buildMessageNotification(User sender, Long roomId, String title, String content) {
        return Notification.builder()
                .sender(sender)
                .targetType(NotificationTargetEnum.SPECIFIC)
                .type(NotificationTypeEnum.NEW_MESSAGE)
                .status(NotificationStatusEnum.NONE)
                .title(title)
                .content(content)
                .roomId(roomId)
                .build();
    }

    private void sendNotification(NotificationRecipient state, String event) {
        NotificationResponse response = notificationMapper.toNotificationResponse(state.getNotification(), state);
        realtimeHelper.sendToUser(state.getRecipient().getUsername(), event, response);
    }

    private String truncate(String content) {
        return content.length() <= MAX_NOTIFICATION_CONTENT_LENGTH
                ? content
                : content.substring(0, MAX_NOTIFICATION_CONTENT_LENGTH);
    }
}
