package com.dienxoaychieu.chat.modules.user.helpers.notification;

import com.dienxoaychieu.chat.core.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.realtime.RealtimeEvents;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRepository;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.modules.user.mappers.NotificationMapper;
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

// Tạo/gộp thông báo tin nhắn mới, nhắc tên (@Mention) và đánh dấu đã đọc theo phòng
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

    // Tạo mới hoặc gộp thông báo tin nhắn / nhắc tên (@Mention) theo phòng chat và tôn trọng cấu hình tắt thông báo cá nhân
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

        Set<Long> mentionSet = mentionedUserIds != null
                ? new HashSet<>(mentionedUserIds)
                : Collections.emptySet();

        List<User> recipients = roomDetails.stream()
                .filter(detail -> detail.getUser() != null && !detail.getUser().getId().equals(sender.getId()))
                .filter(detail -> !detail.isNotificationsSilenced())
                .map(RoomDetail::getUser)
                .toList();
        if (recipients.isEmpty()) {
            return;
        }

        String title = roomName != null && !roomName.isBlank() ? roomName : sender.getName();
        String safePreview = previewContent != null ? previewContent : "";
        String standardContent = truncate(sender.getName() + ": " + safePreview);
        String mentionContent = truncate(sender.getName() + " đã nhắc đến bạn: " + safePreview);

        List<User> mentionedRecipients = recipients.stream()
                .filter(user -> mentionSet.contains(user.getId()))
                .toList();
        List<User> standardRecipients = recipients.stream()
                .filter(user -> !mentionSet.contains(user.getId()))
                .toList();

        dispatchMentionNotifications(sender, roomId, title, mentionContent, mentionedRecipients);
        dispatchGroupedMessageNotifications(sender, roomId, title, standardContent, standardRecipients);
    }

    // Tự động đánh dấu đã đọc toàn bộ thông báo NEW_MESSAGE và MENTION của một phòng khi user mở phòng chat
    @Transactional
    public void markRoomMessagesAsRead(User user, Long roomId) {
        int updatedRows = recipientRepository.markRoomMessageNotificationsAsRead(
                user.getId(),
                ROOM_MESSAGE_NOTIFICATION_TYPES,
                roomId
        );
        if (updatedRows > 0) {
            realtimeHelper.sendRoomMessagesRead(user.getUsername(), roomId);
        }
    }

    private void dispatchMentionNotifications(
            User sender,
            Long roomId,
            String title,
            String mentionContent,
            List<User> mentionedRecipients
    ) {
        if (mentionedRecipients.isEmpty()) {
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

        savedStates.forEach(state -> sendNotification(state, RealtimeEvents.NEW_NOTIFICATION));
    }

    private void dispatchGroupedMessageNotifications(
            User sender,
            Long roomId,
            String title,
            String content,
            List<User> recipients
    ) {
        if (recipients.isEmpty()) {
            return;
        }

        Map<Long, NotificationRecipient> unreadByRecipient = recipientRepository
                .findUnreadMessageStatesByRoom(
                        roomId,
                        NotificationTypeEnum.NEW_MESSAGE,
                        recipients.stream().map(User::getId).toList()
                )
                .stream()
                .collect(Collectors.toMap(
                        state -> state.getRecipient().getId(),
                        Function.identity(),
                        (first, ignored) -> first
                ));

        List<NotificationRecipient> updatedStates = new ArrayList<>();
        List<Notification> existingNotifications = new ArrayList<>();
        List<User> newNotificationRecipients = new ArrayList<>();
        List<Notification> newNotifications = new ArrayList<>();

        for (User recipient : recipients) {
            NotificationRecipient existingState = unreadByRecipient.get(recipient.getId());
            if (existingState != null) {
                Notification existingNotification = existingState.getNotification();
                existingNotification.setSender(sender);
                existingNotification.setTitle(title);
                existingNotification.setContent(content);
                existingNotifications.add(existingNotification);
                updatedStates.add(existingState);
                continue;
            }

            newNotifications.add(Notification.builder()
                    .sender(sender)
                    .targetType(NotificationTargetEnum.SPECIFIC)
                    .type(NotificationTypeEnum.NEW_MESSAGE)
                    .status(NotificationStatusEnum.NONE)
                    .title(title)
                    .content(content)
                    .roomId(roomId)
                    .build());
            newNotificationRecipients.add(recipient);
        }

        notificationRepository.saveAll(existingNotifications);
        List<Notification> savedNotifications = notificationRepository.saveAll(newNotifications);

        List<NotificationRecipient> newStates = new ArrayList<>();
        for (int index = 0; index < savedNotifications.size(); index++) {
            newStates.add(NotificationRecipient.builder()
                    .notification(savedNotifications.get(index))
                    .recipient(newNotificationRecipients.get(index))
                    .build());
        }
        List<NotificationRecipient> savedNewStates = recipientRepository.saveAll(newStates);

        updatedStates.forEach(state -> sendNotification(state, RealtimeEvents.NOTIFICATION_UPDATED));
        savedNewStates.forEach(state -> sendNotification(state, RealtimeEvents.NEW_NOTIFICATION));
    }

    // Chuyển đổi DTO và đẩy sự kiện thông báo realtime tới người nhận
    private void sendNotification(NotificationRecipient state, String event) {
        NotificationResponse response = notificationMapper.toNotificationResponse(
                state.getNotification(),
                state
        );
        realtimeHelper.sendToUser(state.getRecipient().getUsername(), event, response);
    }

    // Cắt ngắn nội dung xem trước tin nhắn nếu vượt quá giới hạn ký tự
    private String truncate(String content) {
        return content.length() <= MAX_NOTIFICATION_CONTENT_LENGTH
                ? content
                : content.substring(0, MAX_NOTIFICATION_CONTENT_LENGTH);
    }
}
