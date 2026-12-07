package com.dienxoaychieu.chat.modules.user.services.report;

import com.dienxoaychieu.chat.core.entities.ModerationAlert;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.enums.ModerationActionEnum;
import com.dienxoaychieu.chat.core.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.core.interfaces.ICreate;
import com.dienxoaychieu.chat.core.repositories.ModerationAlertRepository;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.modules.user.dtos.report.ReportCreateRequest;
import com.dienxoaychieu.chat.modules.user.dtos.report.ReportResponse;
import com.dienxoaychieu.chat.modules.user.helpers.report.ReportTargetResolver;
import com.dienxoaychieu.chat.modules.user.helpers.report.ReportTargetResolver.AlertTargetContext;
import com.dienxoaychieu.chat.modules.user.validators.ReportValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xử lý tạo báo cáo vi phạm (tin nhắn, người dùng, phòng) vào hàng đợi kiểm duyệt
@Service("reportCreateService")
@RequiredArgsConstructor
public class ReportCreateService implements ICreate<ReportResponse, ReportCreateRequest> {

    private final ModerationAlertRepository moderationAlertRepository;
    private final BaseUserService baseUserService;
    private final ReportTargetResolver reportTargetResolver;
    private final ReportValidator reportValidator;

    // Tiếp nhận báo cáo vi phạm từ người dùng và đẩy vào hàng đợi ModerationAlert để Admin xử lý
    @Override
    @Transactional
    public ReportResponse create(ReportCreateRequest request) {
        User reporter = baseUserService.getCurrentUser();
        reportValidator.validateNotDuplicatePending(reporter.getId(), request.getTargetType(), request.getTargetId());

        AlertTargetContext targetContext = reportTargetResolver.resolve(
                reporter, request.getTargetType(), request.getTargetId()
        );
        String reason = request.getReason() != null ? request.getReason().trim() : null;
        String summary = (reason != null && !reason.isEmpty())
                ? "Báo cáo từ người dùng @" + reporter.getUsername() + ": " + reason
                : "Báo cáo từ người dùng @" + reporter.getUsername();

        ModerationAlert alert = ModerationAlert.builder()
                .targetType(request.getTargetType())
                .targetId(request.getTargetId())
                .offender(targetContext.offender())
                .room(targetContext.room())
                .category(request.getCategory())
                .flaggedContent(targetContext.flaggedContent())
                .aiSummary(summary)
                .reportedBy(reporter)
                .reportReason(reason)
                .status(ModerationStatusEnum.PENDING)
                .actionTaken(ModerationActionEnum.NONE)
                .build();

        ModerationAlert saved = moderationAlertRepository.save(alert);

        return ReportResponse.builder()
                .id(saved.getId())
                .targetType(saved.getTargetType())
                .targetId(saved.getTargetId())
                .category(saved.getCategory())
                .reason(saved.getReportReason())
                .status(saved.getStatus())
                .createdAt(saved.getCreatedAt())
                .build();
    }
}
