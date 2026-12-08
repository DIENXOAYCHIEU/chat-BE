package com.dienxoaychieu.chat.modules.room.application.helper;

import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomInviteCreateRequest;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomInvite;
import com.dienxoaychieu.chat.modules.room.domain.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import java.time.LocalDateTime;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Kiểm tra điều kiện tạo, truy vấn và tham gia phòng nhóm qua mã mời
@Component
@RequiredArgsConstructor
public class RoomInviteValidator {

    private final RoomDetailRepository roomDetailRepository;
    private final RoomLockValidator roomLockValidator;

    public void validateCreateRequest(RoomInviteCreateRequest request) {
        if (request == null || request.getRoomId() == null) {
            throw new BadRequestException("ID phòng không được để trống.");
        }
        if (request.getExpiresAt() != null && !request.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("Thời gian hết hạn của link mời phải ở tương lai.");
        }
        if (request.getMaxUses() != null && request.getMaxUses() < 1) {
            throw new BadRequestException("Số lượt sử dụng tối đa phải lớn hơn hoặc bằng 1.");
        }
    }

    public void validateUsableGroupInvite(RoomInvite invite) {
        if (!invite.isValid()) {
            throw new BadRequestException("Link mời đã hết hạn, hết lượt sử dụng hoặc đã bị thu hồi.");
        }
        Room room = invite.getRoom();
        if (room.getType() != RoomTypeEnum.GROUP) {
            throw new BadRequestException("Link mời chỉ áp dụng cho phòng chat nhóm.");
        }
        roomLockValidator.validate(room);
    }

    public void validateNotAlreadyMemberOrPending(Long roomId, Long userId) {
        Optional<RoomDetail> existingDetail = roomDetailRepository.findByRoomIdAndUserId(roomId, userId);
        if (existingDetail.isEmpty()) {
            return;
        }

        MemberStatusEnum status = existingDetail.get().getStatus();
        if (status == MemberStatusEnum.APPROVED) {
            throw new BadRequestException("Bạn đã là thành viên của nhóm này rồi.");
        }
        if (status == MemberStatusEnum.PENDING) {
            throw new BadRequestException("Yêu cầu tham gia của bạn đang chờ quản trị viên duyệt.");
        }
    }
}
