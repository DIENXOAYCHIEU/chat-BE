package com.dienxoaychieu.chat.modules.audit.event;

// Sự kiện ghi nhận nhật ký kiểm toán nội bộ qua Spring ApplicationEventPublisher
public record AuditLogEvent(
        String action,
        String targetType,
        Long targetId,
        String reason,
        String details
) {
}
