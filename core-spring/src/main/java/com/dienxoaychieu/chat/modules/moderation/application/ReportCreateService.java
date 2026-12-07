package com.dienxoaychieu.chat.modules.moderation.application;

import com.dienxoaychieu.chat.modules.moderation.api.dto.request.ReportCreateRequest;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.ReportResponse;
import com.dienxoaychieu.chat.modules.moderation.domain.ModerationActionEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.ModerationAlert;
import com.dienxoaychieu.chat.modules.moderation.domain.ModerationAlertRepository;
import com.dienxoaychieu.chat.modules.moderation.domain.ModerationStatusEnum;
import com.dienxoaychieu.chat.modules.user.application.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.User;
import com.dienxoaychieu.chat.shared.web.interfaces.ICreate;
import com.dienxoaychieu.chat.modules.moderation.application.ReportTargetResolver.AlertTargetContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xử lý tạo báo cáo vi phạm (tin nhắn, người dùng, phòng) vào hàng đợi kiểm duyệt
@Service("reportCreateService")
@RequiredArgsConstructor
public class ReportCreateService implements ICreate<ReportResponse, ReportCreateRequest> {

    private final ModerationAlertRepository moderationAlertRepository;
    private final UserQueryService baseUserService;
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
