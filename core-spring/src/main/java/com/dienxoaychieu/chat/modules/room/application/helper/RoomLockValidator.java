package com.dienxoaychieu.chat.modules.room.application.helper;

import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.common.exception.ForbiddenException;
import org.springframework.stereotype.Component;

// Kiểm tra phòng chat có đang bị khóa hay không trước khi cho phép thao tác
@Component
public class RoomLockValidator {
    public void validate(Room room) {
        if (room != null && room.isLocked()) {
            String reason = (room.getLockReason() != null && !room.getLockReason().isBlank())
                    ? room.getLockReason()
                    : "Phòng trò chuyện tạm khóa do vi phạm tiêu chuẩn cộng đồng";
            throw new ForbiddenException("Không thể thao tác: " + reason);
        }
    }
}
