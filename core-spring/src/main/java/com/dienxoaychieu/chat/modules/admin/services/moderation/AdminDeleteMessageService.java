package com.dienxoaychieu.chat.modules.admin.services.moderation;

import com.dienxoaychieu.chat.core.enums.AuditActionEnum;
import com.dienxoaychieu.chat.core.interfaces.IDelete;
import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.services.message.BaseMessageService;
import com.dienxoaychieu.chat.modules.admin.dtos.moderation.AdminModerationMessageResponse;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminModerationMapper;
import com.dienxoaychieu.chat.modules.admin.services.audit.AdminAuditLogService;
import com.dienxoaychieu.chat.modules.admin.helpers.moderation.AdminModerationRealtimeHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xóa mềm tin nhắn vi phạm theo chỉ định của quản trị viên và ghi audit log
@Service
@RequiredArgsConstructor
public class AdminDeleteMessageService implements IDelete<Void, Long> {

    private final BaseMessageService baseMessageService;
    private final AdminModerationMapper adminModerationMapper;
    private final AdminModerationRealtimeHelper adminModerationRealtimeHelper;
    private final AdminAuditLogService adminAuditLogService;

    // Gỡ bỏ tin nhắn vi phạm, phát sự kiện realtime và ghi nhật ký kiểm toán
    @Override
    @Transactional
    public Void delete(Long messageId) {
        Message deleted = baseMessageService.softDeleteById(messageId);
        AdminModerationMessageResponse payload = adminModerationMapper.toModerationMessageResponse(deleted);
        if (deleted.getRoom() != null) {
            adminModerationRealtimeHelper.sendDeletedMessage(deleted.getRoom().getId(), payload);
        }

        adminAuditLogService.record(
                AuditActionEnum.DELETE_MESSAGE,
                "MESSAGE",
                messageId,
                "Gỡ tin nhắn vi phạm tiêu chuẩn cộng đồng",
                deleted.getRoom() != null ? "roomId=" + deleted.getRoom().getId() : null
        );
        return null;
    }
}
