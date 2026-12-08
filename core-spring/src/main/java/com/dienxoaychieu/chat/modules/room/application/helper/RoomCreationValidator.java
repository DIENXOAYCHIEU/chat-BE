package com.dienxoaychieu.chat.modules.room.application.helper;

import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomCreateRequest;
import com.dienxoaychieu.chat.modules.room.domain.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import java.util.Set;
import org.springframework.stereotype.Component;

// Kiểm tra điều kiện hợp lệ khi tạo phòng chat mới (PRIVATE / GROUP)
@Component
public class RoomCreationValidator {

    public void validate(RoomCreateRequest request, Set<Long> memberIds) {
        if (request.getType() == RoomTypeEnum.PRIVATE && memberIds.size() != 1) {
            throw new BadRequestException("Phòng chat cá nhân (PRIVATE) phải có đúng 1 thành viên khác.");
        }

        if (request.getType() == RoomTypeEnum.GROUP
                && (request.getName() == null || request.getName().trim().isEmpty())) {
            throw new BadRequestException("Tên nhóm không được để trống khi tạo phòng nhóm.");
        }
    }
}
