package com.dienxoaychieu.chat.modules.admin.services.audit;

import com.dienxoaychieu.chat.core.enums.AuditActionEnum;
import com.dienxoaychieu.chat.core.entities.AdminAuditLog;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.AdminAuditLogRepository;
import com.dienxoaychieu.chat.modules.admin.dtos.audit.AdminAuditLogResponse;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminAuditLogMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

// Ghi nhận và truy vấn lịch sử thao tác quản trị (Audit Log)
@Service
@RequiredArgsConstructor
public class AdminAuditLogService {

    private final AdminAuditLogRepository adminAuditLogRepository;
    private final BaseUserService baseUserService;
    private final AdminAuditLogMapper adminAuditLogMapper;

    // Ghi nhận nhật ký kiểm toán thao tác nhạy cảm của ADMIN/DEV kèm lý do và địa chỉ IP
    @Transactional
    public void record(
            AuditActionEnum action,
            String targetType,
            Long targetId,
            String reason,
            String details
    ) {
        User actor = baseUserService.getCurrentUser();
        AdminAuditLog entry = AdminAuditLog.builder()
                .actor(actor)
                .actorUsername(actor.getUsername())
                .actorRole(actor.getRole())
                .action(action)
                .targetType(targetType)
                .targetId(targetId)
                .reason(truncate(reason, 500))
                .details(truncate(details, 1000))
                .ipAddress(resolveClientIp())
                .build();
        adminAuditLogRepository.save(entry);
    }

    // Truy vấn danh sách nhật ký kiểm toán hệ thống theo bộ lọc
    @Transactional(readOnly = true)
    public Page<AdminAuditLogResponse> getAuditLogs(
            Long actorId,
            AuditActionEnum action,
            String targetType,
            String keyword,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            Pageable pageable
    ) {
        Page<AdminAuditLog> page = adminAuditLogRepository.filterAuditLogs(
                actorId, action, targetType, keyword, fromDate, toDate, pageable
        );
        return adminAuditLogMapper.toResponsePage(page);
    }

    private String resolveClientIp() {
        if (!(RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs)) {
            return "SYSTEM";
        }
        HttpServletRequest request = attrs.getRequest();
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }

    private String truncate(String value, int maxLength) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.length() <= maxLength ? trimmed : trimmed.substring(0, maxLength);
    }
}
