package com.dienxoaychieu.chat.modules.admin.helpers.moderation;

import com.dienxoaychieu.chat.core.entities.ModerationAlert;
import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.NotificationRecipient;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.core.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.core.enums.RoleEnum;
import com.dienxoaychieu.chat.core.properties.AppProperties;
import com.dienxoaychieu.chat.core.repositories.ModerationAlertRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRecipientRepository;
import com.dienxoaychieu.chat.core.repositories.NotificationRepository;
import com.dienxoaychieu.chat.modules.admin.dtos.moderation.ModerationResolveRequest;
import com.dienxoaychieu.chat.modules.admin.dtos.notification.AdminNotificationResponse;
import com.dienxoaychieu.chat.modules.admin.helpers.notification.AdminNotificationRealtimeHelper;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminNotificationMapper;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Gửi cảnh cáo chính thức và tự động khóa tài khoản khi vượt ngưỡng vi phạm
@Component
@RequiredArgsConstructor
public class ModerationWarningHelper {

    private final ModerationAlertRepository moderationAlertRepository;
    private final NotificationRepository notificationRepository;
    private final NotificationRecipientRepository notificationRecipientRepository;
    private final AdminNotificationMapper adminNotificationMapper;
    private final AdminNotificationRealtimeHelper adminNotificationRealtimeHelper;
    private final ModerationAccountLockHelper moderationAccountLockHelper;
    private final AppProperties appProperties;

    public void warnUser(ModerationAlert alert, User currentAdmin, ModerationResolveRequest request) {
        User offender = alert.getOffender();
        long confirmedViolations = moderationAlertRepository.countByOffenderIdAndStatus(
                offender.getId(), ModerationStatusEnum.CONFIRMED
        );
        int threshold = Math.max(1, appProperties.getModeration().getAutoLockWarningThreshold());
        int autoLockDays = Math.max(1, appProperties.getModeration().getAutoLockDays());

        boolean shouldAutoLock = confirmedViolations >= threshold
                && offender.getRole() == RoleEnum.USER
                && !offender.isLocked();

        String warningContent = buildWarningContent(alert, request, confirmedViolations, threshold, autoLockDays, shouldAutoLock);
        sendOfficialWarningNotification(currentAdmin, offender, warningContent);

        if (shouldAutoLock) {
            autoLockOffender(offender, confirmedViolations, autoLockDays);
        }
    }

    private String buildWarningContent(
            ModerationAlert alert,
            ModerationResolveRequest request,
            long confirmedViolations,
            int threshold,
            int autoLockDays,
            boolean shouldAutoLock
    ) {
        String detailNote = (request.getAdminNote() != null && !request.getAdminNote().isBlank())
                ? request.getAdminNote()
                : alert.getCategory().name();

        return shouldAutoLock
                ? "Tài khoản của bạn đã nhận cảnh cáo vi phạm (" + detailNote
                        + "). Tổng số lần vi phạm: " + confirmedViolations + "/" + threshold
                        + ". Hệ thống đã tự động khóa tài khoản trong " + autoLockDays + " ngày."
                : "Bạn nhận được cảnh cáo chính thức về hành vi vi phạm (" + detailNote
                        + "). Số lần vi phạm hiện tại: " + confirmedViolations + "/" + threshold
                        + ". Nếu vượt ngưỡng, tài khoản sẽ bị tự động khóa.";
    }

    private void autoLockOffender(User offender, long confirmedViolations, int autoLockDays) {
        String autoLockReason = "Tự động khóa " + autoLockDays
                + " ngày do vượt ngưỡng cảnh cáo vi phạm (" + confirmedViolations + " lần)";
        moderationAccountLockHelper.lockUserAccount(
                offender,
                autoLockReason,
                LocalDateTime.now().plusDays(autoLockDays)
        );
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
