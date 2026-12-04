package com.dienxoaychieu.chat.modules.user.validators;

import com.dienxoaychieu.chat.core.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.repositories.ContactRepository;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Kiểm tra hai người dùng có chặn nhau trong phòng chat 1-1 hay không
@Component
@RequiredArgsConstructor
public class PrivateRoomBlockValidator {

    private final RoomDetailRepository roomDetailRepository;
    private final ContactRepository contactRepository;

    // Từ chối gửi tin nhắn trong phòng PRIVATE nếu một trong hai thành viên đã chặn nhau
    public void validateNotBlocked(Room room, Long senderId) {
        if (room == null || room.getType() != RoomTypeEnum.PRIVATE || senderId == null) {
            return;
        }
        RoomDetail otherMember = roomDetailRepository.findOtherMemberInPrivateRoom(room.getId(), senderId)
                .orElse(null);
        if (otherMember == null || otherMember.getUser() == null) {
            return;
        }
        if (contactRepository.existsBlockedBetween(senderId, otherMember.getUser().getId())) {
            throw new ForbiddenException("Không thể gửi tin nhắn vì hai người dùng đã chặn nhau.");
        }
    }
}
