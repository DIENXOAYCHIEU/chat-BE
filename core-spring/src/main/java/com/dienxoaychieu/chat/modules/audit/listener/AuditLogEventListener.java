package com.dienxoaychieu.chat.modules.audit.listener;

import com.dienxoaychieu.chat.modules.audit.application.service.AdminAuditLogService;
import com.dienxoaychieu.chat.modules.audit.domain.enums.AuditActionEnum;
import com.dienxoaychieu.chat.common.event.AuditLogEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

// Tự động ghi nhật ký kiểm toán khi nhận AuditLogEvent từ bất kỳ module nào
@Component
@RequiredArgsConstructor
public class AuditLogEventListener {

    private final AdminAuditLogService adminAuditLogService;

    @EventListener
    public void onAuditLogEvent(AuditLogEvent event) {
        AuditActionEnum action = AuditActionEnum.valueOf(event.action());
        adminAuditLogService.record(
                action,
                event.targetType(),
                event.targetId(),
                event.reason(),
                event.details()
        );
    }
}
