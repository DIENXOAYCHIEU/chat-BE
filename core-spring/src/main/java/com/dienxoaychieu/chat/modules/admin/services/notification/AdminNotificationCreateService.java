package com.dienxoaychieu.chat.modules.admin.services.notification;

import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.enums.AuditActionEnum;
import com.dienxoaychieu.chat.core.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.core.interfaces.ICreate;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRepository;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.modules.admin.dtos.notification.AdminNotificationCreateRequest;
import com.dienxoaychieu.chat.modules.admin.dtos.notification.AdminNotificationResponse;
import com.dienxoaychieu.chat.modules.admin.helpers.notification.AdminNotificationRealtimeHelper;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminNotificationMapper;
import com.dienxoaychieu.chat.modules.admin.services.audit.AdminAuditLogService;
import com.dienxoaychieu.chat.modules.admin.validators.AdminNotificationValidator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Tạo và phát thông báo hệ thống tới toàn bộ hoặc nhóm người dùng chỉ định
@Service("adminNotificationCreateService")
@RequiredArgsConstructor
public class AdminNotificationCreateService
        implements ICreate<AdminNotificationResponse, AdminNotificationCreateRequest> {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final BaseUserService baseUserService;
    private final AdminNotificationMapper adminNotificationMapper;
    private final AdminNotificationRealtimeHelper adminRealtimeHelper;
    private final AdminAuditLogService adminAuditLogService;
    private final AdminNotificationValidator adminNotificationValidator;

    @Override
    @Transactional
    public AdminNotificationResponse create(AdminNotificationCreateRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        adminNotificationValidator.validateCreateRequest(currentUser, request);

        Notification savedNotification = notificationRepository.save(buildNotification(currentUser, request));
        List<User> recipients = persistRecipientsIfNeeded(savedNotification, request);

        AdminNotificationResponse response = adminNotificationMapper.toAdminNotificationResponse(savedNotification);
        broadcastNotification(request.getTargetType(), recipients, response);
        recordAudit(savedNotification, request);
        return response;
    }

    private Notification buildNotification(User sender, AdminNotificationCreateRequest request) {
        return Notification.builder()
                .sender(sender)
                .targetType(request.getTargetType())
                .type(request.getType() != null ? request.getType() : NotificationTypeEnum.ADMIN_ANNOUNCEMENT)
                .status(NotificationStatusEnum.NONE)
                .title(request.getTitle())
                .content(request.getContent())
                .build();
    }

    private List<User> persistRecipientsIfNeeded(Notification savedNotification, AdminNotificationCreateRequest request) {
        if (request.getTargetType() != NotificationTargetEnum.SPECIFIC) {
            return List.of();
        }
        List<User> recipients = baseUserService.findAllByIds(request.getRecipientIds());
        List<NotificationRecipient> recipientRecords = recipients.stream()
                .map(user -> NotificationRecipient.builder()
                        .notification(savedNotification)
                        .recipient(user)
                        .build())
                .toList();
        recipientRepository.saveAll(recipientRecords);
        return recipients;
    }

    private void broadcastNotification(
            NotificationTargetEnum targetType,
            List<User> recipients,
            AdminNotificationResponse response
    ) {
        if (targetType == NotificationTargetEnum.ALL) {
            adminRealtimeHelper.sendBroadcastToAll(response);
        } else {
            adminRealtimeHelper.sendBroadcastToUsers(
                    recipients.stream().map(User::getUsername).toList(),
                    response
            );
        }
    }

    private void recordAudit(Notification savedNotification, AdminNotificationCreateRequest request) {
        adminAuditLogService.record(
                AuditActionEnum.BROADCAST_NOTIFICATION,
                "NOTIFICATION",
                savedNotification.getId(),
                request.getTitle(),
                "targetType=" + request.getTargetType() + ", type=" + savedNotification.getType()
        );
    }
}
