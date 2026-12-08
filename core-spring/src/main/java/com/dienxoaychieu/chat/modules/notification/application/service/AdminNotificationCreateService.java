package com.dienxoaychieu.chat.modules.notification.application.service;

import com.dienxoaychieu.chat.common.event.AuditLogEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.dienxoaychieu.chat.modules.notification.api.mapper.AdminNotificationMapper;
import com.dienxoaychieu.chat.modules.notification.api.dto.request.AdminNotificationCreateRequest;
import com.dienxoaychieu.chat.modules.notification.api.dto.response.AdminNotificationResponse;
import com.dienxoaychieu.chat.modules.notification.domain.entity.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.entity.NotificationRecipient;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRecipientRepository;
import com.dienxoaychieu.chat.modules.notification.domain.repository.NotificationRepository;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.usecase.CreateUseCase;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.notification.application.helper.AdminNotificationRealtimeHelper;
import com.dienxoaychieu.chat.modules.notification.application.helper.AdminNotificationValidator;

// Tạo và phát thông báo hệ thống tới toàn bộ hoặc nhóm người dùng chỉ định
@Service("adminNotificationCreateService")
@RequiredArgsConstructor
public class AdminNotificationCreateService
        implements CreateUseCase<AdminNotificationResponse, AdminNotificationCreateRequest> {

    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository recipientRepository;
    private final UserQueryService baseUserService;
    private final AdminNotificationMapper adminNotificationMapper;
    private final AdminNotificationRealtimeHelper adminRealtimeHelper;
    private final ApplicationEventPublisher eventPublisher;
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
        eventPublisher.publishEvent(new AuditLogEvent("BROADCAST_NOTIFICATION",
                "NOTIFICATION",
                savedNotification.getId(),
                request.getTitle(),
                "targetType=" + request.getTargetType() + ", type=" + savedNotification.getType()
        ));
    }
}
