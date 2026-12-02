package com.dienxoaychieu.chat.services.admin.notification;

import com.dienxoaychieu.chat.common.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.entities.Notification;
import com.dienxoaychieu.chat.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.IDelete;
import com.dienxoaychieu.chat.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.repositories.NotificationRepository;
import com.dienxoaychieu.chat.services.admin.notification.helper.AdminNotificationRealtimeHelper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminRevokeNotificationService implements IDelete<Void, Long> {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final AdminNotificationRealtimeHelper adminRealtimeHelper;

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
            recipientRepository.deleteBulkByNotificationId(broadcastId);
            notificationRepository.delete(notification);
            adminRealtimeHelper.sendNotificationDeletedToAll(broadcastId);
        } else {
            List<String> recipientUsernames = recipientRepository.findRecipientUsernamesByNotificationId(broadcastId);
            recipientRepository.deleteBulkByNotificationId(broadcastId);
            notificationRepository.delete(notification);
            adminRealtimeHelper.sendNotificationDeletedToUsers(recipientUsernames, broadcastId);
        }

        return null;
    }
}
