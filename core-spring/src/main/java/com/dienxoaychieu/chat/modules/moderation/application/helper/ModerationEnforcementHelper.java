package com.dienxoaychieu.chat.modules.moderation.application.helper;

import com.dienxoaychieu.chat.modules.message.application.service.BaseMessageService;
import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.message.domain.repository.MessageRepository;
import com.dienxoaychieu.chat.modules.moderation.api.mapper.AdminModerationMapper;
import com.dienxoaychieu.chat.modules.moderation.api.dto.request.ModerationResolveRequest;
import com.dienxoaychieu.chat.modules.moderation.domain.entity.ModerationAlert;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.modules.room.application.service.AdminRoomLockService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Điều phối các biện pháp xử phạt kiểm duyệt (gỡ tin nhắn, khóa user/phòng, cảnh cáo)
@Component
@RequiredArgsConstructor
public class ModerationEnforcementHelper {

    private final MessageRepository messageRepository;
    private final AdminRoomLockService adminRoomLockService;
    private final BaseMessageService baseMessageService;
    private final AdminModerationMapper adminModerationMapper;
    private final AdminModerationRealtimeHelper adminModerationRealtimeHelper;
    private final AdminTargetUserValidator adminTargetUserValidator;
    private final ModerationAccountLockHelper moderationAccountLockHelper;
    private final ModerationWarningHelper moderationWarningHelper;

    // Áp dụng hành động xử lý tương ứng sau khi admin xác nhận cảnh báo vi phạm
    public void apply(ModerationAlert alert, User currentAdmin, ModerationResolveRequest request) {
        switch (request.getAction()) {
            case DELETE_MESSAGE -> handleDeleteMessage(alert);
            case LOCK_USER -> handleLockUser(alert, request);
            case LOCK_ROOM -> handleLockRoom(alert, request);
            case WARN_USER -> moderationWarningHelper.warnUser(alert, currentAdmin, request);
            case NONE -> {
            }
        }
    }

    private void handleDeleteMessage(ModerationAlert alert) {
        if (alert.getTargetType() != ModerationTargetTypeEnum.MESSAGE) {
            return;
        }
        messageRepository.findById(alert.getTargetId()).ifPresent(msg -> {
            Message deleted = baseMessageService.softDelete(msg);
            if (deleted.getRoom() != null) {
                adminModerationRealtimeHelper.sendDeletedMessage(
                        deleted.getRoom().getId(),
                        adminModerationMapper.toModerationMessageResponse(deleted)
                );
            }
        });
    }

    private void handleLockUser(ModerationAlert alert, ModerationResolveRequest request) {
        User offender = alert.getOffender();
        adminTargetUserValidator.validate(offender);
        moderationAccountLockHelper.lockUserAccount(offender, resolveReason(request, alert), request.getLockUntil());
    }

    private void handleLockRoom(ModerationAlert alert, ModerationResolveRequest request) {
        if (alert.getRoom() == null) {
            return;
        }
        adminRoomLockService.setRoomLock(alert.getRoom(), true, resolveReason(request, alert));
    }

    private String resolveReason(ModerationResolveRequest request, ModerationAlert alert) {
        return request.getAdminNote() != null && !request.getAdminNote().isBlank()
                ? request.getAdminNote()
                : alert.getAiSummary();
    }
}
