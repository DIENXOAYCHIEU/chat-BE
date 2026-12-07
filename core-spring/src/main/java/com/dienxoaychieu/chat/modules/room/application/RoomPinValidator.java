package com.dienxoaychieu.chat.modules.room.application;

import com.dienxoaychieu.chat.modules.room.domain.RoomPermission;
import com.dienxoaychieu.chat.modules.message.domain.Message;
import com.dienxoaychieu.chat.modules.room.domain.MemberRoleEnum;
import com.dienxoaychieu.chat.modules.room.domain.PinnedMessageRepository;
import com.dienxoaychieu.chat.modules.room.domain.Room;
import com.dienxoaychieu.chat.modules.room.domain.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.RoomTypeEnum;
import com.dienxoaychieu.chat.shared.exceptions.BadRequestException;
import com.dienxoaychieu.chat.shared.exceptions.DuplicateResourceException;
import com.dienxoaychieu.chat.shared.exceptions.ForbiddenException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Kiểm tra quyền và điều kiện hợp lệ khi ghim / bỏ ghim tin nhắn trong phòng
@Component
@RequiredArgsConstructor
public class RoomPinValidator {

    private final PinnedMessageRepository pinnedMessageRepository;

    public void validatePinPermission(Room room, RoomDetail memberDetail) {
        if (room.getType() == RoomTypeEnum.GROUP && !memberDetail.getRole().hasPermission(RoomPermission.PIN_MESSAGES)) {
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
