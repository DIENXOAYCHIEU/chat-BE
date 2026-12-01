package com.dienxoaychieu.chat.validators;

import com.dienxoaychieu.chat.entities.Room;
import com.dienxoaychieu.chat.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.interfaces.IValidate;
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