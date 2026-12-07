package com.dienxoaychieu.chat.modules.user.validators;

import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.core.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.DuplicateResourceException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.repositories.PinnedMessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Kiểm tra quyền và điều kiện hợp lệ khi ghim / bỏ ghim tin nhắn trong phòng
@Component
@RequiredArgsConstructor
public class RoomPinValidator {

    private final PinnedMessageRepository pinnedMessageRepository;

    public void validatePinPermission(Room room, RoomDetail memberDetail) {
        if (room.getType() == RoomTypeEnum.GROUP && memberDetail.getRole() != MemberRoleEnum.ADMIN) {
            throw new ForbiddenException("Chỉ quản trị viên phòng (ADMIN) mới có quyền ghim hoặc bỏ ghim tin nhắn.");
        }
    }

    public void validatePinnableMessage(Long roomId, Message message) {
        if (!message.getRoom().getId().equals(roomId)) {
            throw new BadRequestException("Tin nhắn không thuộc về phòng chat này.");
        }
        if (message.isDeleted()) {
            throw new BadRequestException("Không thể ghim tin nhắn đã bị thu hồi.");
        }
        if (pinnedMessageRepository.existsByRoomIdAndMessageId(roomId, message.getId())) {
            throw new DuplicateResourceException("Tin nhắn này đã được ghim trước đó.");
        }
    }
}
