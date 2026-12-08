package com.dienxoaychieu.chat.modules.notification.application.service;

import com.dienxoaychieu.chat.common.event.AuditLogEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.dienxoaychieu.chat.modules.notification.domain.entity.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRepository;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.common.exception.ForbiddenException;
import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import com.dienxoaychieu.chat.common.usecase.DeleteUseCase;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.notification.application.helper.AdminNotificationRealtimeHelper;

// Thu hồi thông báo hệ thống đã gửi và đồng bộ xóa realtime
@Service
@RequiredArgsConstructor
public class AdminRevokeNotificationService implements DeleteUseCase<Void, Long> {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final AdminNotificationRealtimeHelper adminRealtimeHelper;
    private final ApplicationEventPublisher eventPublisher;

    // Thu hồi thông báo hệ thống của Admin, xóa dữ liệu liên quan và phát sự kiện realtime để gỡ khỏi giao diện
    @Override
    @Transactional
    public Void delete(Long broadcastId) {
        Notification notification = notificationRepository.findById(broadcastId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông báo hệ thống"));

        // Đảm bảo Admin chỉ có thể thu hồi thông báo hệ thống (SYSTEM), tránh xóa nhầm thông báo riêng tư của User
        if (notification.getType() != NotificationTypeEnum.SYSTEM) {
            throw new ForbiddenException("Chỉ có thể thu hồi thông báo hệ thống");
        }

        if (notification.getTargetType() == NotificationTargetEnum.ALL) {
            recipientRepository.deleteAllByNotificationId(broadcastId);
            notificationRepository.delete(notification);
            adminRealtimeHelper.sendNotificationDeletedToAll(broadcastId);
        } else {
            List<String> recipientUsernames = recipientRepository.findRecipientUsernamesByNotificationId(broadcastId);
            recipientRepository.deleteAllByNotificationId(broadcastId);
            notificationRepository.delete(notification);
            adminRealtimeHelper.sendNotificationDeletedToUsers(recipientUsernames, broadcastId);
        }

        eventPublisher.publishEvent(new AuditLogEvent("REVOKE_NOTIFICATION",
                "NOTIFICATION",
                broadcastId,
                "Thu hồi thông báo hệ thống",
                "title=" + notification.getTitle()
        ));
        return null;
    }
}
