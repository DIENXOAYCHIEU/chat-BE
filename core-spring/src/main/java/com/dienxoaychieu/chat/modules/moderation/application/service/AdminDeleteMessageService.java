package com.dienxoaychieu.chat.modules.moderation.application.service;

import com.dienxoaychieu.chat.common.event.AuditLogEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.dienxoaychieu.chat.modules.message.application.service.BaseMessageService;
import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.moderation.api.mapper.AdminModerationMapper;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.AdminModerationMessageResponse;
import com.dienxoaychieu.chat.common.usecase.DeleteUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.moderation.application.helper.AdminModerationRealtimeHelper;

// Xóa mềm tin nhắn vi phạm theo chỉ định của quản trị viên và ghi audit log
@Service
@RequiredArgsConstructor
public class AdminDeleteMessageService implements DeleteUseCase<Void, Long> {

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
