package com.dienxoaychieu.chat.modules.notification.listener;

import com.dienxoaychieu.chat.modules.notification.api.mapper.AdminNotificationMapper;
import com.dienxoaychieu.chat.modules.notification.api.dto.AdminNotificationResponse;
import com.dienxoaychieu.chat.modules.notification.application.AdminNotificationRealtimeHelper;
import com.dienxoaychieu.chat.modules.notification.domain.model.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.model.NotificationRecipient;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRepository;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.modules.user.application.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.model.User;
import com.dienxoaychieu.chat.modules.moderation.event.AdminWarningNotificationEvent;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

// Lắng nghe sự kiện thông báo từ các module khác (cảnh cáo vi phạm, tương tác hệ thống...)
@Component
@RequiredArgsConstructor
public class NotificationDomainEventListener {

    private final UserQueryService baseUserService;
    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository notificationRecipientRepository;
    private final AdminNotificationMapper adminNotificationMapper;
    private final AdminNotificationRealtimeHelper adminNotificationRealtimeHelper;

    @EventListener
    @Transactional
    public void onAdminWarning(AdminWarningNotificationEvent event) {
        User admin = baseUserService.findById(event.adminId());
        User offender = baseUserService.findById(event.offenderId());

        Notification notification = notificationRepository.save(
                Notification.builder()
                        .sender(admin)
                        .targetType(NotificationTargetEnum.SPECIFIC)
                        .type(NotificationTypeEnum.ADMIN_ANNOUNCEMENT)
                        .status(NotificationStatusEnum.NONE)
                        .title(event.title())
                        .content(event.content())
                        .build()
        );

        notificationRecipientRepository.save(
                NotificationRecipient.builder()
                        .notification(notification)
                        .recipient(offender)
                        .build()
        );

        AdminNotificationResponse payload = adminNotificationMapper.toAdminNotificationResponse(notification);
        adminNotificationRealtimeHelper.sendBroadcastToUsers(List.of(event.offenderUsername()), payload);
    }
}
