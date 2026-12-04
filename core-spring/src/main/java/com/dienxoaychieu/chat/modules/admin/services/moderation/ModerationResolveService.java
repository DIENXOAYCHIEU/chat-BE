package com.dienxoaychieu.chat.modules.admin.services.moderation;

import com.dienxoaychieu.chat.core.entities.ModerationAlert;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.enums.AuditActionEnum;
import com.dienxoaychieu.chat.core.enums.ModerationActionEnum;
import com.dienxoaychieu.chat.core.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.repositories.ModerationAlertRepository;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.modules.admin.services.audit.AdminAuditLogService;
import com.dienxoaychieu.chat.modules.admin.dtos.moderation.ModerationAlertResponse;
import com.dienxoaychieu.chat.modules.admin.dtos.moderation.ModerationResolveRequest;
import com.dienxoaychieu.chat.modules.admin.helpers.moderation.ModerationEnforcementHelper;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminModerationMapper;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Dịch vụ xử lý và kết luận cảnh báo kiểm duyệt (xác nhận/bỏ qua) và ghi nhật ký quản trị
@Service
@RequiredArgsConstructor
public class ModerationResolveService implements IUpdate<ModerationAlertResponse, ModerationResolveRequest> {

    private final ModerationAlertRepository moderationAlertRepository;
    private final BaseUserService baseUserService;
    private final AdminModerationMapper adminModerationMapper;
    private final ModerationEnforcementHelper moderationEnforcementHelper;
    private final AdminAuditLogService adminAuditLogService;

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
        adminAuditLogService.record(
                AuditActionEnum.RESOLVE_MODERATION_ALERT,
                "MODERATION_ALERT",
                alert.getId(),
                request.getAdminNote(),
                "status=" + alert.getStatus() + ", action=" + alert.getActionTaken()
                        + ", offenderId=" + (alert.getOffender() != null ? alert.getOffender().getId() : null)
        );
    }
}
