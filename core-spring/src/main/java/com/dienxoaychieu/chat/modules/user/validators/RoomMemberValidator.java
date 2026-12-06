package com.dienxoaychieu.chat.modules.user.validators;

import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.core.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.core.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Kiểm tra quyền quản trị viên và điều kiện rời/xóa thành viên trong phòng nhóm
@Component
@RequiredArgsConstructor
public class RoomMemberValidator {

    private final RoomDetailRepository roomDetailRepository;
    private final BaseRoomService baseRoomService;

    // Kiểm tra phòng là nhóm và người thực hiện phải là ADMIN đang hoạt động
    public RoomDetail validateGroupAdmin(Room room, Long userId, String actionForbiddenMessage) {
        if (room.getType() != RoomTypeEnum.GROUP) {
            throw new BadRequestException("Tính năng này chỉ áp dụng cho phòng chat nhóm.");
        }
        RoomDetail member = baseRoomService.findMemberDetail(room.getId(), userId);
        if (member.getRole() != MemberRoleEnum.ADMIN) {
            throw new ForbiddenException(actionForbiddenMessage);
        }
        return member;
    }

    public void validateCanRemoveOthers(Set<Long> removeIds, Long currentUserId, MemberRoleEnum currentRole) {
        boolean removingOthers = removeIds.stream().anyMatch(userId -> !userId.equals(currentUserId));
        if (removingOthers && currentRole != MemberRoleEnum.ADMIN) {
            throw new BadRequestException("Chỉ quản trị viên (ADMIN) mới có quyền xóa thành viên khác khỏi nhóm.");
        }
    }

    public void validateAdminCanLeave(
            Long roomId,
            Long currentUserId,
            MemberRoleEnum currentRole,
            Set<Long> removeIds
    ) {
        if (!removeIds.contains(currentUserId) || currentRole != MemberRoleEnum.ADMIN) {
            return;
        }

        long adminCount = roomDetailRepository.countByRoomIdAndRoleAndStatus(
                roomId, MemberRoleEnum.ADMIN, MemberStatusEnum.APPROVED
        );
        long totalMembers = roomDetailRepository.countByRoomIdAndStatus(roomId, MemberStatusEnum.APPROVED);
        if (adminCount <= 1 && totalMembers > 1) {
            throw new BadRequestException(
                    "Bạn là quản trị viên duy nhất, hãy chuyển quyền ADMIN cho người khác trước khi rời nhóm."
            );
        }
    }
}
