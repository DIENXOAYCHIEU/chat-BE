package com.dienxoaychieu.chat.modules.admin.helpers.moderation;

import com.dienxoaychieu.chat.config.AppProperties;
import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.ModerationAlert;
import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.core.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.core.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.core.enums.RoleEnum;
import com.dienxoaychieu.chat.core.repositories.MessageRepository;
import com.dienxoaychieu.chat.core.repositories.ModerationAlertRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRepository;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import com.dienxoaychieu.chat.core.services.message.BaseMessageService;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.services.user.UserSessionControlService;
import com.dienxoaychieu.chat.modules.admin.dtos.moderation.ModerationResolveRequest;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminModerationMapper;
import com.dienxoaychieu.chat.modules.admin.dtos.notification.AdminNotificationResponse;
import com.dienxoaychieu.chat.modules.admin.helpers.notification.AdminNotificationRealtimeHelper;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminNotificationMapper;
import com.dienxoaychieu.chat.modules.admin.validators.AdminTargetUserValidator;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Thực thi các biện pháp xử phạt kiểm duyệt (gỡ tin nhắn, khóa user/phòng, cảnh cáo tự động khóa)
@Component
@RequiredArgsConstructor
public class ModerationEnforcementHelper {

    private final ModerationAlertRepository moderationAlertRepository;
    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository notificationRecipientRepository;
    private final BaseUserService baseUserService;
    private final BaseRoomService baseRoomService;
    private final BaseMessageService baseMessageService;
    private final AdminModerationMapper adminModerationMapper;
    private final AdminNotificationMapper adminNotificationMapper;
    private final AdminNotificationRealtimeHelper adminNotificationRealtimeHelper;
    private final AdminModerationRealtimeHelper adminModerationRealtimeHelper;
    private final UserSessionControlService userSessionControlService;
    private final AdminTargetUserValidator adminTargetUserValidator;
    private final AppProperties appProperties;

    // Áp dụng hành động xử lý tương ứng sau khi admin xác nhận cảnh báo vi phạm
    public void apply(ModerationAlert alert, User currentAdmin, ModerationResolveRequest request) {
        switch (request.getAction()) {
            case DELETE_MESSAGE -> handleDeleteMessage(alert);
            case LOCK_USER -> handleLockUser(alert, request);
            case LOCK_ROOM -> handleLockRoom(alert, request);
            case WARN_USER -> handleWarnUser(alert, currentAdmin, request);
            case NONE -> {
            }
        }
    }

    private void handleDeleteMessage(ModerationAlert alert) {
        if (alert.getTargetType() != ModerationTargetTypeEnum.MESSAGE) {
            return;
        }
        messageRepository.findById(alert.getTargetId()).ifPresent(msg -> {
            Message deleted = baseMessageService.softDelete(msg);
            if (deleted.getRoom() != null) {
                adminModerationRealtimeHelper.sendDeletedMessage(
                        deleted.getRoom().getId(),
                        adminModerationMapper.toModerationMessageResponse(deleted)
                );
            }
        });
    }

    private void handleLockUser(ModerationAlert alert, ModerationResolveRequest request) {
        User offender = alert.getOffender();
        adminTargetUserValidator.validate(offender);

        String lockReason = request.getAdminNote() != null && !request.getAdminNote().isBlank()
                ? request.getAdminNote()
                : alert.getAiSummary();
        lockUserAccount(offender, lockReason, request.getLockUntil());
    }

    private void handleLockRoom(ModerationAlert alert, ModerationResolveRequest request) {
        if (alert.getRoom() == null) {
            return;
        }
        String lockReason = request.getAdminNote() != null && !request.getAdminNote().isBlank()
                ? request.getAdminNote()
                : alert.getAiSummary();
        baseRoomService.setRoomLock(alert.getRoom(), true, lockReason);
    }

    // Gửi cảnh cáo chính thức và tự động khóa nếu vượt ngưỡng số lần vi phạm
    private void handleWarnUser(ModerationAlert alert, User currentAdmin, ModerationResolveRequest request) {
        User offender = alert.getOffender();
        long confirmedViolations = moderationAlertRepository.countByOffenderIdAndStatus(
                offender.getId(), ModerationStatusEnum.CONFIRMED
        );
        int threshold = Math.max(1, appProperties.getModeration().getAutoLockWarningThreshold());
        int autoLockDays = Math.max(1, appProperties.getModeration().getAutoLockDays());

        String detailNote = (request.getAdminNote() != null && !request.getAdminNote().isBlank())
                ? request.getAdminNote()
                : alert.getCategory().toString();

        boolean shouldAutoLock = confirmedViolations >= threshold
                && offender.getRole() == RoleEnum.USER
                && !offender.isLocked();

        String warningContent = shouldAutoLock
                ? "Tài khoản của bạn đã nhận cảnh cáo vi phạm (" + detailNote
                        + "). Tổng số lần vi phạm: " + confirmedViolations + "/" + threshold
                        + ". Hệ thống đã tự động khóa tài khoản trong " + autoLockDays + " ngày."
                : "Bạn nhận được cảnh cáo chính thức về hành vi vi phạm (" + detailNote
                        + "). Số lần vi phạm hiện tại: " + confirmedViolations + "/" + threshold
                        + ". Nếu vượt ngưỡng, tài khoản sẽ bị tự động khóa.";

        sendOfficialWarningNotification(currentAdmin, offender, warningContent);

        if (shouldAutoLock) {
            String autoLockReason = "Tự động khóa " + autoLockDays
                    + " ngày do vượt ngưỡng cảnh cáo vi phạm (" + confirmedViolations + " lần)";
            lockUserAccount(offender, autoLockReason, LocalDateTime.now().plusDays(autoLockDays));
        }
    }

    private void lockUserAccount(User offender, String reason, LocalDateTime lockedUntil) {
        offender.setLocked(true);
        offender.setLockReason(reason);
        offender.setLockedUntil(lockedUntil);
        baseUserService.revokeRefreshToken(offender);
        userRepository.save(offender);
        userSessionControlService.blacklistAndForceDisconnect(offender, reason);
    }

    private void sendOfficialWarningNotification(User admin, User offender, String content) {
        Notification notification = notificationRepository.save(
                Notification.builder()
                        .sender(admin)
                        .targetType(NotificationTargetEnum.SPECIFIC)
                        .type(NotificationTypeEnum.ADMIN_ANNOUNCEMENT)
                        .status(NotificationStatusEnum.NONE)
                        .title("Cảnh cáo vi phạm tiêu chuẩn cộng đồng")
                        .content(content.length() <= 500 ? content : content.substring(0, 500))
                        .build()
        );

        notificationRecipientRepository.save(
                NotificationRecipient.builder()
                        .notification(notification)
                        .recipient(offender)
                        .build()
        );

        AdminNotificationResponse payload = adminNotificationMapper.toAdminNotificationResponse(notification);
        adminNotificationRealtimeHelper.sendBroadcastToUsers(List.of(offender.getUsername()), payload);
    }
}
