package com.dienxoaychieu.chat.modules.admin.services.notification;

import com.dienxoaychieu.chat.core.enums.AuditActionEnum;
import com.dienxoaychieu.chat.core.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.core.enums.RoleEnum;
import com.dienxoaychieu.chat.core.interfaces.ICreate;
import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRepository;
import com.dienxoaychieu.chat.modules.admin.dtos.notification.AdminNotificationCreateRequest;
import com.dienxoaychieu.chat.modules.admin.dtos.notification.AdminNotificationResponse;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminNotificationMapper;
import com.dienxoaychieu.chat.modules.admin.services.audit.AdminAuditLogService;
import com.dienxoaychieu.chat.modules.admin.helpers.notification.AdminNotificationRealtimeHelper;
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

    @Override
    @Transactional
    public AdminNotificationResponse create(AdminNotificationCreateRequest request) {
        User currentUser = baseUserService.getCurrentUser();

        if (currentUser.getRole() != RoleEnum.ADMIN && currentUser.getRole() != RoleEnum.DEV) {
            throw new ForbiddenException("Bạn không có quyền gửi thông báo hệ thống");
        }

        if (request.getTargetType() == NotificationTargetEnum.SPECIFIC
                && (request.getRecipientIds() == null || request.getRecipientIds().isEmpty())) {
            throw new BadRequestException("Vui lòng chọn ít nhất một người nhận thông báo");
        }

        Notification notification = Notification.builder()
                .sender(currentUser)
                .targetType(request.getTargetType())
                .type(request.getType() != null ? request.getType() : NotificationTypeEnum.ADMIN_ANNOUNCEMENT)
                .status(NotificationStatusEnum.NONE)
                .title(request.getTitle())
                .content(request.getContent())
                .build();

        Notification savedNotification = notificationRepository.save(notification);

        List<User> recipients = List.of();
        if (request.getTargetType() == NotificationTargetEnum.SPECIFIC) {
            recipients = baseUserService.findAllByIds(request.getRecipientIds());
            List<NotificationRecipient> recipientRecords = recipients.stream()
                    .map(user -> NotificationRecipient.builder()
                            .notification(savedNotification)
                            .recipient(user)
                            .build())
                    .toList();
            recipientRepository.saveAll(recipientRecords);
        }

        AdminNotificationResponse response = adminNotificationMapper.toAdminNotificationResponse(savedNotification);
        if (request.getTargetType() == NotificationTargetEnum.ALL) {
            adminRealtimeHelper.sendBroadcastToAll(response);
        } else {
            adminRealtimeHelper.sendBroadcastToUsers(
                    recipients.stream().map(User::getUsername).toList(),
                    response
            );
        }

        adminAuditLogService.record(
                AuditActionEnum.BROADCAST_NOTIFICATION,
                "NOTIFICATION",
                savedNotification.getId(),
                request.getTitle(),
                "targetType=" + request.getTargetType() + ", type=" + savedNotification.getType()
        );
        return response;
    }
}
