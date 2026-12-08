package com.dienxoaychieu.chat.modules.room.application.service;

import com.dienxoaychieu.chat.modules.room.domain.enums.RoomPermission;
import com.dienxoaychieu.chat.modules.room.api.mapper.RoomMapper;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateRoleRequest;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomMemberValidator;

// Thay đổi vai trò (ADMIN/MEMBER) của thành viên trong nhóm
@Service("roomUpdateRoleService")
@RequiredArgsConstructor
public class RoomUpdateRoleService implements UpdateUseCase<RoomMemberResponse, RoomUpdateRoleRequest> {

    private final RoomDetailRepository roomDetailRepository;
    private final RoomQueryService roomQueryService;
    private final UserQueryService baseUserService;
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
        if (request.getRole().hasPermission(RoomPermission.MUTE_MEMBERS)) {
            targetMember.setMuted(false);
            targetMember.setMutedUntil(null);
        }

        RoomDetail savedDetail = roomDetailRepository.save(targetMember);
        return roomMapper.toRoomMemberResponse(savedDetail);
    }
}
