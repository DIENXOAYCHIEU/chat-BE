package com.dienxoaychieu.chat.modules.room.application.helper;

import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.room.domain.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.modules.user.domain.repository.ContactRepository;
import com.dienxoaychieu.chat.common.exception.ForbiddenException;
import java.util.List;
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
        assertNotBlockedBetween(senderId, otherMember.getUser().getId());
    }

    public void validateNotBlocked(Room room, Long senderId, List<RoomDetail> preloadedDetails) {
        if (room == null || room.getType() != RoomTypeEnum.PRIVATE || senderId == null || preloadedDetails == null) {
            return;
        }
        preloadedDetails.stream()
                .map(RoomDetail::getUser)
                .filter(user -> user != null && !user.getId().equals(senderId))
                .findFirst()
                .ifPresent(otherUser -> assertNotBlockedBetween(senderId, otherUser.getId()));
    }

    private void assertNotBlockedBetween(Long userId1, Long userId2) {
        if (contactRepository.existsBlockedBetween(userId1, userId2)) {
            throw new ForbiddenException("Không thể gửi tin nhắn vì hai người dùng đã chặn nhau.");
        }
    }
}
