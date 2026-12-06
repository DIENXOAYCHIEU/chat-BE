package com.dienxoaychieu.chat.modules.admin.helpers.moderation;

import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.ModerationAlert;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.core.repositories.MessageRepository;
import com.dienxoaychieu.chat.core.services.message.BaseMessageService;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.modules.admin.dtos.moderation.ModerationResolveRequest;
import com.dienxoaychieu.chat.modules.admin.mappers.AdminModerationMapper;
import com.dienxoaychieu.chat.modules.admin.validators.AdminTargetUserValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Điều phối các biện pháp xử phạt kiểm duyệt (gỡ tin nhắn, khóa user/phòng, cảnh cáo)
@Component
@RequiredArgsConstructor
public class ModerationEnforcementHelper {

    private final MessageRepository messageRepository;
    private final BaseRoomService baseRoomService;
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
        baseRoomService.setRoomLock(alert.getRoom(), true, resolveReason(request, alert));
    }

    private String resolveReason(ModerationResolveRequest request, ModerationAlert alert) {
        return request.getAdminNote() != null && !request.getAdminNote().isBlank()
                ? request.getAdminNote()
                : alert.getAiSummary();
    }
}
