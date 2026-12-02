package com.dienxoaychieu.chat.modules.user.validators;

import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.common.interfaces.IValidate;
import org.springframework.stereotype.Component;

@Component
public class RoomLockValidator implements IValidate<Room> {

    @Override
    public void validate(Room room) {
        if (room != null && room.isLocked()) {
            String reason = (room.getLockReason() != null && !room.getLockReason().isBlank())
                    ? room.getLockReason()
                    : "Phòng trò chuyện tạm khóa do vi phạm tiêu chuẩn cộng đồng";
            throw new ForbiddenException("Không thể thao tác: " + reason);
        }
    }
}