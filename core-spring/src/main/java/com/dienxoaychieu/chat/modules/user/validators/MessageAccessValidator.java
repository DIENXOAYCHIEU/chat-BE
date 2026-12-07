package com.dienxoaychieu.chat.modules.user.validators;

import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MessageAccessValidator {

    private final BaseRoomService baseRoomService;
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
}
