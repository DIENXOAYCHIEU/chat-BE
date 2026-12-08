package com.dienxoaychieu.chat.modules.moderation.application.service;

import com.dienxoaychieu.chat.common.event.AuditLogEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.dienxoaychieu.chat.modules.moderation.api.mapper.AdminModerationMapper;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.ModerationAlertResponse;
import com.dienxoaychieu.chat.modules.moderation.api.dto.request.ModerationResolveRequest;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationActionEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.entity.ModerationAlert;
import com.dienxoaychieu.chat.modules.moderation.domain.repository.ModerationAlertRepository;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.moderation.application.helper.ModerationEnforcementHelper;

// Dịch vụ xử lý và kết luận cảnh báo kiểm duyệt (xác nhận/bỏ qua) và ghi nhật ký quản trị
@Service
@RequiredArgsConstructor
public class ModerationResolveService implements UpdateUseCase<ModerationAlertResponse, ModerationResolveRequest> {

    private final ModerationAlertRepository moderationAlertRepository;
    private final UserQueryService baseUserService;
    private final AdminModerationMapper adminModerationMapper;
    private final ModerationEnforcementHelper moderationEnforcementHelper;
    private final ApplicationEventPublisher eventPublisher;

    // Cập nhật trạng thái cảnh báo kiểm duyệt, áp dụng hình phạt nếu xác nhận và ghi audit log
    @Override
    @Transactional
    public ModerationAlertResponse update(ModerationResolveRequest request) {
        if (request.getStatus() == ModerationStatusEnum.PENDING) {
            throw new BadRequestException("Trạng thái xử lý phải là CONFIRMED hoặc DISMISSED");
        }

        ModerationAlert alert = moderationAlertRepository.findById(request.getAlertId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy cảnh báo kiểm duyệt"));

        User currentAdmin = baseUserService.getCurrentUser();

        alert.setStatus(request.getStatus());
        alert.setAdminNote(request.getAdminNote());
        alert.setReviewedByAdmin(currentAdmin);
        alert.setReviewedAt(LocalDateTime.now());

        if (request.getStatus() == ModerationStatusEnum.DISMISSED) {
            alert.setActionTaken(ModerationActionEnum.NONE);
            ModerationAlert saved = moderationAlertRepository.save(alert);
            recordAudit(saved, request);
            return adminModerationMapper.toAlertResponse(saved);
        }

        alert.setActionTaken(request.getAction());
        ModerationAlert saved = moderationAlertRepository.saveAndFlush(alert);
        moderationEnforcementHelper.apply(saved, currentAdmin, request);
        recordAudit(saved, request);
        return adminModerationMapper.toAlertResponse(saved);
    }

    private void recordAudit(ModerationAlert alert, ModerationResolveRequest request) {
        eventPublisher.publishEvent(new AuditLogEvent("RESOLVE_MODERATION_ALERT",
                "MODERATION_ALERT",
                alert.getId(),
                request.getAdminNote(),
                "status=" + alert.getStatus() + ", action=" + alert.getActionTaken()
                        + ", offenderId=" + (alert.getOffender() != null ? alert.getOffender().getId() : null)
        ));
    }
}
