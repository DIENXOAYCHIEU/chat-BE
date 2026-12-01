package com.dienxoaychieu.chat.services.user.room;

import com.dienxoaychieu.chat.common.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.dtos.room.RoomMemberResponse;
import com.dienxoaychieu.chat.dtos.room.RoomUpdateRoleRequest;
import com.dienxoaychieu.chat.entities.Room;
import com.dienxoaychieu.chat.entities.RoomDetail;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.interfaces.IQueryRoom;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.mappers.user.RoomMapper;
import com.dienxoaychieu.chat.repositories.RoomDetailRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("roomUpdateRoleService")
@RequiredArgsConstructor
public class RoomUpdateRoleService implements IUpdate<RoomMemberResponse, RoomUpdateRoleRequest> {

    private final RoomDetailRepository roomDetailRepository;
    private final IQueryRoom roomQueryService;
    private final IQueryUser userQueryService;
    private final RoomMapper roomMapper;

    @Override
    @Transactional
    public RoomMemberResponse update(RoomUpdateRoleRequest request) {
        User currentUser = userQueryService.getCurrentUser();
        Room room = roomQueryService.findEntityById(request.getRoomId());

        if (room.getType() != RoomTypeEnum.GROUP) {
            throw new BadRequestException("Tính năng phân quyền chỉ áp dụng cho phòng chat nhóm.");
        }

        RoomDetail currentMember = roomQueryService.findMemberDetail(room.getId(), currentUser.getId());
        if (currentMember.getRole() != MemberRoleEnum.ADMIN) {
            throw new BadRequestException("Chỉ quản trị viên (ADMIN) mới có quyền thay đổi vai trò thành viên.");
        }

        RoomDetail targetMember = roomQueryService.findMemberDetail(room.getId(), request.getTargetUserId());

        if (targetMember.getRole() == request.getRole()) {
            throw new BadRequestException("Thành viên này hiện đã giữ vai trò " + request.getRole().name() + ".");
        }

        if (targetMember.getRole() == MemberRoleEnum.ADMIN && request.getRole() == MemberRoleEnum.MEMBER) {
            long adminCount = roomDetailRepository.countByRoomIdAndRole(room.getId(), MemberRoleEnum.ADMIN);
            if (adminCount <= 1) {
                throw new BadRequestException("Nhóm phải có ít nhất một quản trị viên (ADMIN). Hãy trao quyền ADMIN cho người khác trước.");
            }
        }

        targetMember.setRole(request.getRole());
        if (request.getRole() == MemberRoleEnum.ADMIN) {
            targetMember.setIsMuted(false);
            targetMember.setMutedUntil(null);
        }

        RoomDetail savedDetail = roomDetailRepository.save(targetMember);
        return roomMapper.toRoomMemberResponse(savedDetail);
    }
}
