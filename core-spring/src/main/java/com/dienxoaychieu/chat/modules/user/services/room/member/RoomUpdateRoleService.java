package com.dienxoaychieu.chat.modules.user.services.room.member;

import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomUpdateRoleRequest;
import com.dienxoaychieu.chat.modules.user.mappers.RoomMapper;
import com.dienxoaychieu.chat.modules.user.services.room.RoomQueryService;
import com.dienxoaychieu.chat.modules.user.validators.RoomMemberValidator;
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
    private final RoomMemberValidator roomMemberValidator;

    // Cập nhật vai trò thành viên trong nhóm chat (tự động gỡ khóa nhắn tin nếu thăng cấp lên ADMIN)
    @Override
    @Transactional
    public RoomMemberResponse update(RoomUpdateRoleRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        Room room = roomQueryService.findEntityById(request.getRoomId());

        roomMemberValidator.validateGroupAdmin(
                room, currentUser.getId(), "Chỉ quản trị viên (ADMIN) mới có quyền thay đổi vai trò thành viên."
        );

        RoomDetail targetMember = roomQueryService.findMemberDetail(room.getId(), request.getTargetUserId());
        roomMemberValidator.validateRoleUpdate(room.getId(), targetMember, request.getRole());

        targetMember.setRole(request.getRole());
        if (request.getRole() == MemberRoleEnum.ADMIN) {
            targetMember.setMuted(false);
            targetMember.setMutedUntil(null);
        }

        RoomDetail savedDetail = roomDetailRepository.save(targetMember);
        return roomMapper.toRoomMemberResponse(savedDetail);
    }
}
