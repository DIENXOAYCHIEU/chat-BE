package com.dienxoaychieu.chat.modules.message.application;

import com.dienxoaychieu.chat.modules.room.application.RoomQueryService;
import com.dienxoaychieu.chat.modules.room.application.PrivateRoomBlockValidator;
import com.dienxoaychieu.chat.modules.room.application.RoomLockValidator;
import com.dienxoaychieu.chat.modules.room.domain.model.Room;
import com.dienxoaychieu.chat.modules.room.domain.model.RoomDetail;
import com.dienxoaychieu.chat.modules.user.domain.model.User;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MessageAccessValidator {

    private final RoomQueryService baseRoomService;
    private final RoomLockValidator roomLockValidator;
    private final PrivateRoomBlockValidator privateRoomBlockValidator;

    public void validateRoomAccess(Room room, User currentUser, String chatLockedMessage) {
        roomLockValidator.validate(room);
        RoomDetail memberDetail = baseRoomService.findMemberDetail(room.getId(), currentUser.getId());
        if (memberDetail.isChatLocked()) {
            throw new BadRequestException(chatLockedMessage);
        }
        privateRoomBlockValidator.validateNotBlocked(room, currentUser.getId());
    }

    public void validatePreloadedRoomAccess(
            Room room,
            User currentUser,
            List<RoomDetail> roomDetails,
            String chatLockedMessage
    ) {
        roomLockValidator.validate(room);
        RoomDetail memberDetail = roomDetails.stream()
                .filter(d -> d.getUser() != null && d.getUser().getId().equals(currentUser.getId()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin thành viên trong phòng này."));
        if (memberDetail.isChatLocked()) {
            throw new BadRequestException(chatLockedMessage);
        }
        privateRoomBlockValidator.validateNotBlocked(room, currentUser.getId(), roomDetails);
    }
}
