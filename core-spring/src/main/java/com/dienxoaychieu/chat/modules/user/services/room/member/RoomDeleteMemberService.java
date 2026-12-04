package com.dienxoaychieu.chat.modules.user.services.room.member;

import com.dienxoaychieu.chat.core.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomUpdateMemberRequest;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.modules.user.services.room.RoomQueryService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.modules.user.mappers.RoomMapper;
import com.dienxoaychieu.chat.modules.user.helpers.room.RoomMemberManagementHelper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xóa thành viên khỏi nhóm hoặc cho phép thành viên tự rời nhóm
@Service("roomDeleteMemberService")
@RequiredArgsConstructor
public class RoomDeleteMemberService implements IUpdate<RoomResponse, RoomUpdateMemberRequest> {

    private final RoomQueryService roomQueryService;
    private final BaseUserService userQueryService;
    private final RoomMapper roomMapper;
    private final RoomMemberManagementHelper memberManagementHelper;

    @Override
    @Transactional
    public RoomResponse update(RoomUpdateMemberRequest request) {
        User currentUser = userQueryService.getCurrentUser();
        Room room = roomQueryService.findEntityById(request.getRoomId());

        if (room.getType() != RoomTypeEnum.GROUP) {
            throw new BadRequestException("Không thể xóa thành viên trong phòng chat cá nhân.");
        }

        RoomDetail currentMember = roomQueryService.findMemberDetail(room.getId(), currentUser.getId());
        List<RoomDetail> updatedDetails = memberManagementHelper.removeMembers(
                room, currentUser, currentMember, request.getRemoveMemberIds()
        );
        return roomMapper.toRoomResponse(room, updatedDetails, currentUser.getId());
    }
}
