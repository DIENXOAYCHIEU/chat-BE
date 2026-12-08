package com.dienxoaychieu.chat.modules.notification.application.service;

import com.dienxoaychieu.chat.modules.notification.domain.entity.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.entity.NotificationRecipient;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRepository;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.notification.application.helper.NotificationRealtimeHelper;

// Đánh dấu đã đọc toàn bộ thông báo của người dùng hiện tại
@Service("notificationMarkAllReadService")
@RequiredArgsConstructor
public class NotificationMarkAllReadService implements UpdateUseCase<Void, Void> {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final UserQueryService baseUserService;
    private final NotificationRealtimeHelper realtimeHelper;

    // Đánh dấu tất cả thông báo (cá nhân & toàn cục) của người dùng hiện tại là đã đọc
    @Override
    @Transactional
    public Void update(Void request) {
        User currentUser = baseUserService.getCurrentUser();

        // 1. Đánh dấu đã đọc toàn bộ bản ghi đã tồn tại (bao gồm cả SPECIFIC và ALL đã có record chưa đọc)
        int updatedExisting = recipientRepository.markAllExistingAsRead(currentUser.getId());

        // 2. Lấy các thông báo ALL chưa từng có record trong notification_recipients của user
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

        // 3. Chỉ bắn sự kiện WebSocket nếu thực sự có thông báo chuyển sang đã đọc
        if (updatedExisting > 0 || !unreadGlobals.isEmpty()) {
            realtimeHelper.sendReadAll(currentUser.getUsername());
        }

        return null;
    }
}
