package com.dienxoaychieu.chat.modules.user.services.room.member;

import com.dienxoaychieu.chat.core.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.core.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.core.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomUpdateRoleRequest;
import com.dienxoaychieu.chat.modules.user.services.room.RoomQueryService;
import com.dienxoaychieu.chat.modules.user.mappers.RoomMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Thay đổi vai trò (ADMIN/MEMBER) của thành viên trong nhóm
@Service("roomUpdateRoleService")
@RequiredArgsConstructor
public class RoomUpdateRoleService implements IUpdate<RoomMemberResponse, RoomUpdateRoleRequest> {

    private final RoomDetailRepository roomDetailRepository;
    private final RoomQueryService roomQueryService;
    private final BaseUserService baseUserService;
    private final RoomMapper roomMapper;

    // Cập nhật vai trò thành viên trong nhóm chat (tự động gỡ khóa nhắn tin nếu thăng cấp lên ADMIN)
    @Override
    @Transactional
    public RoomMemberResponse update(RoomUpdateRoleRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        Room room = roomQueryService.findEntityById(request.getRoomId());

        if (room.getType() != RoomTypeEnum.GROUP) {
            throw new BadRequestException("Tính năng phân quyền chỉ áp dụng cho phòng chat nhóm.");
        }

        RoomDetail currentMember = roomQueryService.findMemberDetail(room.getId(), currentUser.getId());
        if (currentMember.getRole() != MemberRoleEnum.ADMIN) {
            throw new ForbiddenException("Chỉ quản trị viên (ADMIN) mới có quyền thay đổi vai trò thành viên.");
        }

        RoomDetail targetMember = roomQueryService.findMemberDetail(room.getId(), request.getTargetUserId());

        if (targetMember.getRole() == request.getRole()) {
            throw new BadRequestException("Thành viên này hiện đã giữ vai trò " + request.getRole().name() + ".");
        }

        if (targetMember.getRole() == MemberRoleEnum.ADMIN && request.getRole() == MemberRoleEnum.MEMBER) {
            long adminCount = roomDetailRepository.countByRoomIdAndRoleAndStatus(
                    room.getId(), MemberRoleEnum.ADMIN, MemberStatusEnum.APPROVED
            );
            if (adminCount <= 1) {
                throw new BadRequestException("Nhóm phải có ít nhất một quản trị viên (ADMIN). Hãy trao quyền ADMIN cho người khác trước.");
            }
        }

        targetMember.setRole(request.getRole());
        if (request.getRole() == MemberRoleEnum.ADMIN) {
            targetMember.setMuted(false);
            targetMember.setMutedUntil(null);
        }

        RoomDetail savedDetail = roomDetailRepository.save(targetMember);
        return roomMapper.toRoomMemberResponse(savedDetail);
    }
}
