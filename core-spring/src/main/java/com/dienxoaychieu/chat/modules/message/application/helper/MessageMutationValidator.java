package com.dienxoaychieu.chat.modules.message.application.helper;

import com.dienxoaychieu.chat.modules.room.domain.enums.RoomPermission;
import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.message.domain.enums.MessageTypeEnum;
import com.dienxoaychieu.chat.modules.room.application.service.RoomQueryService;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomLockValidator;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.common.exception.ForbiddenException;
import com.dienxoaychieu.chat.common.constants.AppConstants;
import java.time.Duration;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Kiểm tra điều kiện chỉnh sửa, thu hồi, chuyển tiếp và thả cảm xúc cho tin nhắn
@Component
@RequiredArgsConstructor
public class MessageMutationValidator {

    private final RoomQueryService baseRoomService;
    private final RoomLockValidator roomLockValidator;

    public void validateEditable(Message message, User currentUser) {
        if (message.isDeleted()) {
            throw new BadRequestException("Không thể chỉnh sửa tin nhắn đã bị thu hồi.");
        }
        if (message.getType() != MessageTypeEnum.TEXT) {
            throw new BadRequestException("Chỉ hỗ trợ chỉnh sửa tin nhắn văn bản (TEXT).");
        }
        if (message.getSender() == null || !message.getSender().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Bạn chỉ có thể chỉnh sửa tin nhắn của chính mình.");
        }
        if (isTimeExpired(message.getCreatedAt(), AppConstants.MESSAGE_EDIT_TIME_LIMIT_MINUTES)) {
            throw new BadRequestException(
                    "Đã quá thời gian " + AppConstants.MESSAGE_EDIT_TIME_LIMIT_MINUTES + " phút để chỉnh sửa tin nhắn."
            );
        }
    }

    public void validateDeletable(
            Message message,
            User currentUser,
            RoomDetail memberDetail,
            long recallTimeLimitMinutes
    ) {
        if (message.isDeleted()) {
            throw new BadRequestException("Tin nhắn này đã được thu hồi trước đó.");
        }

        boolean isSender = message.getSender() != null && message.getSender().getId().equals(currentUser.getId());
        boolean isRoomAdmin = memberDetail.getRole().hasPermission(RoomPermission.DELETE_ANY_MESSAGE);
        if (!isSender && !isRoomAdmin) {
            throw new ForbiddenException("Bạn không có quyền thu hồi tin nhắn này.");
        }

        if (!isRoomAdmin && isTimeExpired(message.getCreatedAt(), recallTimeLimitMinutes)) {
            throw new BadRequestException("Đã quá thời gian " + recallTimeLimitMinutes + " phút để thu hồi tin nhắn.");
        }
    }

    public void validateForwardable(Message sourceMessage, Long currentUserId) {
        if (sourceMessage.isDeleted()) {
            throw new BadRequestException("Không thể chuyển tiếp tin nhắn đã bị thu hồi.");
        }
        if (sourceMessage.getType() == MessageTypeEnum.SYSTEM) {
            throw new BadRequestException("Không thể chuyển tiếp tin nhắn hệ thống.");
        }
        baseRoomService.validateMemberInRoom(sourceMessage.getRoom().getId(), currentUserId);
    }

    public void validateReactable(Message message, User currentUser) {
        if (message.isDeleted()) {
            throw new BadRequestException("Không thể thả cảm xúc vào tin nhắn đã bị thu hồi.");
        }
        roomLockValidator.validate(message.getRoom());
        baseRoomService.validateMemberInRoom(message.getRoom().getId(), currentUser.getId());
    }

    private boolean isTimeExpired(LocalDateTime createdAt, long limitMinutes) {
        return createdAt != null && Duration.between(createdAt, LocalDateTime.now()).toMinutes() >= limitMinutes;
    }
}
