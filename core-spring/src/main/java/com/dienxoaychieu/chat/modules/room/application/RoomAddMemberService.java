package com.dienxoaychieu.chat.modules.room.application;

import com.dienxoaychieu.chat.modules.room.api.mapper.RoomMapper;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateMemberRequest;
import com.dienxoaychieu.chat.modules.room.domain.model.Room;
import com.dienxoaychieu.chat.modules.room.domain.model.RoomDetail;
import com.dienxoaychieu.chat.modules.user.application.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.model.User;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Gửi lời mời trực tiếp thêm thành viên vào nhóm
@Service("roomAddMemberService")
@RequiredArgsConstructor
public class RoomAddMemberService implements UpdateUseCase<RoomResponse, RoomUpdateMemberRequest> {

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

        roomMemberValidator.validateGroupRoom(room, "Không thể mời thành viên vào phòng chat cá nhân.");

        // Kiểm tra người mời hiện đang là thành viên của nhóm
        roomQueryService.findMemberDetail(room.getId(), currentUser.getId());

        List<RoomDetail> currentDetails = memberManagementHelper.inviteMembers(
                room, currentUser, request.getAddMemberIds()
        );
        return roomMapper.toRoomResponse(room, currentDetails, currentUser.getId());
    }
}
