package com.dienxoaychieu.chat.modules.room.application;

import com.dienxoaychieu.chat.modules.room.api.RoomMapper;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateMemberRequest;
import com.dienxoaychieu.chat.modules.room.domain.Room;
import com.dienxoaychieu.chat.modules.room.domain.RoomDetail;
import com.dienxoaychieu.chat.modules.user.application.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.User;
import com.dienxoaychieu.chat.shared.web.interfaces.IUpdate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xóa thành viên khỏi nhóm hoặc cho phép thành viên tự rời nhóm
@Service("roomDeleteMemberService")
@RequiredArgsConstructor
public class RoomDeleteMemberService implements IUpdate<RoomResponse, RoomUpdateMemberRequest> {

    private final RoomQueryService roomQueryService;
    private final UserQueryService userQueryService;
    private final RoomMapper roomMapper;
    private final RoomMemberManagementHelper memberManagementHelper;
    private final RoomMemberValidator roomMemberValidator;

    @Override
    @Transactional
    public RoomResponse update(RoomUpdateMemberRequest request) {
        User currentUser = userQueryService.getCurrentUser();
        Room room = roomQueryService.findEntityById(request.getRoomId());

        roomMemberValidator.validateGroupRoom(room, "Không thể xóa thành viên trong phòng chat cá nhân.");

        RoomDetail currentMember = roomQueryService.findMemberDetail(room.getId(), currentUser.getId());
        List<RoomDetail> updatedDetails = memberManagementHelper.removeMembers(
                room, currentUser, currentMember, request.getRemoveMemberIds()
        );
        return roomMapper.toRoomResponse(room, updatedDetails, currentUser.getId());
    }
}
