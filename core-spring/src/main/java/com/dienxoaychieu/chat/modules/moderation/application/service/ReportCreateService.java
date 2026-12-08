package com.dienxoaychieu.chat.modules.moderation.application.service;

import com.dienxoaychieu.chat.modules.moderation.api.dto.request.ReportCreateRequest;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.ReportResponse;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationActionEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.entity.ModerationAlert;
import com.dienxoaychieu.chat.modules.moderation.domain.repository.ModerationAlertRepository;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.usecase.CreateUseCase;
import com.dienxoaychieu.chat.modules.moderation.application.helper.ReportTargetResolver.AlertTargetContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.moderation.application.helper.ReportTargetResolver;
import com.dienxoaychieu.chat.modules.moderation.application.helper.ReportValidator;

// Xử lý tạo báo cáo vi phạm (tin nhắn, người dùng, phòng) vào hàng đợi kiểm duyệt
@Service("reportCreateService")
@RequiredArgsConstructor
public class ReportCreateService implements CreateUseCase<ReportResponse, ReportCreateRequest> {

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
