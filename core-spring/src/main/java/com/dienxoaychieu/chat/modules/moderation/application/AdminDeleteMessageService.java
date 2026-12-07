package com.dienxoaychieu.chat.modules.moderation.application;

import com.dienxoaychieu.chat.shared.events.AuditLogEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.dienxoaychieu.chat.modules.message.application.BaseMessageService;
import com.dienxoaychieu.chat.modules.message.domain.Message;
import com.dienxoaychieu.chat.modules.moderation.api.AdminModerationMapper;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.AdminModerationMessageResponse;
import com.dienxoaychieu.chat.shared.web.interfaces.IDelete;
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
    private final ApplicationEventPublisher eventPublisher;

    // Gỡ bỏ tin nhắn vi phạm, phát sự kiện realtime và ghi nhật ký kiểm toán
    @Override
    @Transactional
    public Void delete(Long messageId) {
        Message deleted = baseMessageService.softDeleteById(messageId);
        AdminModerationMessageResponse payload = adminModerationMapper.toModerationMessageResponse(deleted);
        if (deleted.getRoom() != null) {
            adminModerationRealtimeHelper.sendDeletedMessage(deleted.getRoom().getId(), payload);
        }

        eventPublisher.publishEvent(new AuditLogEvent("DELETE_MESSAGE",
                "MESSAGE",
                messageId,
                "Gỡ tin nhắn vi phạm tiêu chuẩn cộng đồng",
                deleted.getRoom() != null ? "roomId=" + deleted.getRoom().getId() : null
        ));
        return null;
    }
}
