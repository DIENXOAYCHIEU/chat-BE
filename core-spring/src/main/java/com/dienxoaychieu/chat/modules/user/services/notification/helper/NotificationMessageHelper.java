package com.dienxoaychieu.chat.modules.user.services.notification.helper;

import com.dienxoaychieu.chat.common.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.realtime.RealtimeEvents;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRepository;
import com.dienxoaychieu.chat.modules.user.dtos.notification.NotificationResponse;
import com.dienxoaychieu.chat.modules.user.mappers.NotificationMapper;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class NotificationMessageHelper {

    private static final int MAX_NOTIFICATION_CONTENT_LENGTH = 500;

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final NotificationMapper notificationMapper;
    private final NotificationRealtimeHelper realtimeHelper;

    // Tạo mới hoặc gộp thông báo tin nhắn chưa đọc theo phòng chat và đẩy realtime tới các thành viên
    @Transactional
    public void notifyNewMessage(
            User sender,
            Long roomId,
            String roomName,
            String previewContent,
            List<User> roomMembers
    ) {
        List<User> recipients = roomMembers.stream()
                .filter(user -> !user.getId().equals(sender.getId()))
                .toList();
        if (recipients.isEmpty()) {
            return;
        }

        String title = roomName != null && !roomName.isBlank() ? roomName : sender.getName();
        String safePreview = previewContent != null ? previewContent : "";
        String content = truncate(sender.getName() + ": " + safePreview);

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

    // Tự động đánh dấu đã đọc toàn bộ thông báo tin nhắn của một phòng khi user mở phòng chat
    @Transactional
    public void markRoomMessagesAsRead(User user, Long roomId) {
        int updatedRows = recipientRepository.markRoomMessageNotificationsAsRead(
                user.getId(),
                NotificationTypeEnum.NEW_MESSAGE,
                roomId
        );
        if (updatedRows > 0) {
            realtimeHelper.sendRoomMessagesRead(user.getUsername(), roomId);
        }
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
