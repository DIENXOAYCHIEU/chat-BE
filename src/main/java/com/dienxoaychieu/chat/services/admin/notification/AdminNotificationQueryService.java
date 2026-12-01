package com.dienxoaychieu.chat.services.admin.notification;

import com.dienxoaychieu.chat.common.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.dtos.admin.notification.AdminNotificationBroadcastResponse;
import com.dienxoaychieu.chat.entities.Notification;
import com.dienxoaychieu.chat.interfaces.IQueryAdminNotification;
import com.dienxoaychieu.chat.mappers.admin.AdminNotificationMapper;
import com.dienxoaychieu.chat.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.repositories.NotificationRepository;
import com.dienxoaychieu.chat.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminNotificationQueryService implements IQueryAdminNotification {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final UserRepository userRepository;
    private final AdminNotificationMapper adminNotificationMapper;

    @Override
    public Page<AdminNotificationBroadcastResponse> getSentBroadcasts(String keyword, Pageable pageable) {
        long totalActiveUsers = userRepository.count();
        Page<Notification> page = notificationRepository.findAdminBroadcasts(keyword, pageable);

        return page.map(notification -> {
            long totalRecipients = recipientRepository.countByNotificationId(notification.getId());
            long readCount = recipientRepository.countByNotificationIdAndIsReadTrue(notification.getId());
            NotificationTargetEnum scope = (totalRecipients >= totalActiveUsers && totalActiveUsers > 0)
                    ? NotificationTargetEnum.ALL
                    : NotificationTargetEnum.SPECIFIC;

            return adminNotificationMapper.toBroadcastResponse(
                    notification, scope, totalRecipients, readCount
            );
        });
    }
}