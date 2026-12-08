package com.dienxoaychieu.chat.modules.audit.api.admin;

import com.dienxoaychieu.chat.modules.audit.api.dto.response.AdminAuditLogResponse;
import com.dienxoaychieu.chat.modules.audit.application.service.AdminAuditLogService;
import com.dienxoaychieu.chat.modules.audit.domain.enums.AuditActionEnum;
import com.dienxoaychieu.chat.common.web.SuccessResponse;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

// Tiếp nhận API tra cứu nhật ký thao tác của quản trị viên
@RestController
@RequestMapping("/api/v1/admin/audit-logs")
@PreAuthorize("hasAuthority('ADMIN_PANEL_ACCESS')")
@RequiredArgsConstructor
public class AdminAuditLogController {

    private final AdminAuditLogService adminAuditLogService;

    // Lấy danh sách nhật ký kiểm toán thao tác của ADMIN / DEV theo bộ lọc
    @GetMapping
    public ResponseEntity<SuccessResponse<Page<AdminAuditLogResponse>>> getAuditLogs(
            @RequestParam(required = false) Long actorId,
            @RequestParam(required = false) AuditActionEnum action,
            @RequestParam(required = false) String targetType,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fromDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime toDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Pageable pageable = PageRequest.of(page, size);
        Page<AdminAuditLogResponse> logs = adminAuditLogService.getAuditLogs(
                actorId, action, targetType, keyword, fromDate, toDate, pageable
        );
        return ResponseEntity.ok(SuccessResponse.success("Lấy nhật ký kiểm toán hệ thống thành công", logs));
    }
}
