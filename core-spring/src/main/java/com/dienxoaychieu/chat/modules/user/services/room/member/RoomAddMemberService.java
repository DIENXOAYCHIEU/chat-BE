package com.dienxoaychieu.chat.modules.user.services.room.member;

import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomUpdateMemberRequest;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.modules.user.interfaces.IQueryRoom;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.common.interfaces.IUpdate;
import com.dienxoaychieu.chat.modules.user.mappers.RoomMapper;
import com.dienxoaychieu.chat.modules.user.services.room.helper.RoomMemberManagementHelper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("roomAddMemberService")
@RequiredArgsConstructor
public class RoomAddMemberService implements IUpdate<RoomResponse, RoomUpdateMemberRequest> {

    private final IQueryRoom roomQueryService;
    private final IBaseUserService userQueryService;
    private final RoomMapper roomMapper;
    private final RoomMemberManagementHelper memberManagementHelper;

    @Override
    @Transactional
    public RoomResponse update(RoomUpdateMemberRequest request) {
        User currentUser = userQueryService.getCurrentUser();
        Room room = roomQueryService.findEntityById(request.getRoomId());

        if (room.getType() != RoomTypeEnum.GROUP) {
            throw new BadRequestException("Không thể mời thành viên vào phòng chat cá nhân.");
        }

        // Kiểm tra người mời hiện đang là thành viên của nhóm
        roomQueryService.findMemberDetail(room.getId(), currentUser.getId());

        List<RoomDetail> currentDetails = memberManagementHelper.inviteMembers(
                room, currentUser, request.getAddMemberIds()
        );
        return roomMapper.toRoomResponse(room, currentDetails, currentUser.getId());
    }
}
