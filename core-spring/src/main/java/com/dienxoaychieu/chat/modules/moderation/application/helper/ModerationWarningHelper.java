package com.dienxoaychieu.chat.modules.moderation.application.helper;

import com.dienxoaychieu.chat.modules.moderation.event.AdminWarningNotificationEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.dienxoaychieu.chat.modules.moderation.api.dto.request.ModerationResolveRequest;
import com.dienxoaychieu.chat.modules.moderation.domain.entity.ModerationAlert;
import com.dienxoaychieu.chat.modules.moderation.domain.repository.ModerationAlertRepository;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.user.domain.enums.RoleEnum;
import com.dienxoaychieu.chat.infrastructure.properties.AppProperties;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Gửi cảnh cáo chính thức và tự động khóa tài khoản khi vượt ngưỡng vi phạm
@Component
@RequiredArgsConstructor
public class ModerationWarningHelper {

    private final ModerationAlertRepository moderationAlertRepository;
    private final ModerationAccountLockHelper moderationAccountLockHelper;
    private final AppProperties appProperties;
    private final ApplicationEventPublisher eventPublisher;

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
        String truncated = content.length() <= 500 ? content : content.substring(0, 500);
        eventPublisher.publishEvent(new AdminWarningNotificationEvent(
                admin.getId(),
                offender.getId(),
                offender.getUsername(),
                "Cảnh cáo vi phạm tiêu chuẩn cộng đồng",
                truncated
        ));
    }
}
