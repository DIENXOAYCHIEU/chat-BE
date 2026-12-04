package com.dienxoaychieu.chat.modules.admin.services.notification;

import com.dienxoaychieu.chat.core.enums.AuditActionEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.core.interfaces.IDelete;
import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRepository;
import com.dienxoaychieu.chat.modules.admin.services.audit.AdminAuditLogService;
import com.dienxoaychieu.chat.modules.admin.helpers.notification.AdminNotificationRealtimeHelper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Thu hồi thông báo hệ thống đã gửi và đồng bộ xóa realtime
@Service
@RequiredArgsConstructor
public class AdminRevokeNotificationService implements IDelete<Void, Long> {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final AdminNotificationRealtimeHelper adminRealtimeHelper;
    private final AdminAuditLogService adminAuditLogService;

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

        adminAuditLogService.record(
                AuditActionEnum.REVOKE_NOTIFICATION,
                "NOTIFICATION",
                broadcastId,
                "Thu hồi thông báo hệ thống",
                "title=" + notification.getTitle()
        );
        return null;
    }
}
