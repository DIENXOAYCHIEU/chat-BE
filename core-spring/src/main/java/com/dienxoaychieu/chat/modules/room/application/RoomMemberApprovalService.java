package com.dienxoaychieu.chat.modules.room.application;

import com.dienxoaychieu.chat.modules.room.api.RoomMapper;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomMemberApprovalRequest;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.room.broker.RoomMemberCacheService;
import com.dienxoaychieu.chat.modules.room.domain.MemberRoleEnum;
import com.dienxoaychieu.chat.modules.room.domain.MemberStatusEnum;
import com.dienxoaychieu.chat.modules.room.domain.Room;
import com.dienxoaychieu.chat.modules.room.domain.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.user.application.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.User;
import com.dienxoaychieu.chat.shared.exceptions.BadRequestException;
import com.dienxoaychieu.chat.shared.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.shared.web.interfaces.IUpdate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Duyệt hoặc từ chối yêu cầu tham gia nhóm qua link mời
@Service("roomMemberApprovalService")
@RequiredArgsConstructor
public class RoomMemberApprovalService implements IUpdate<RoomMemberResponse, RoomMemberApprovalRequest> {

    private final RoomDetailRepository roomDetailRepository;
    private final RoomQueryService baseRoomService;
    private final UserQueryService baseUserService;
    private final RoomMemberValidator roomMemberValidator;
    private final RoomNotificationHelper roomNotificationHelper;
    private final RoomMemberCacheService roomMemberCacheService;
    private final RoomMapper roomMapper;
    private final RoomLockValidator roomLockValidator;

    // Duyệt hoặc từ chối yêu cầu tham gia nhóm đang nằm trong hàng đợi chờ (chỉ ADMIN)
    @Override
    @Transactional
    public RoomMemberResponse update(RoomMemberApprovalRequest request) {
        roomMemberValidator.validateApprovalStatus(request.getStatus());

        User admin = baseUserService.getCurrentUser();
        Room room = baseRoomService.findEntityById(request.getRoomId());

        roomLockValidator.validate(room);
        roomMemberValidator.validateGroupAdmin(
                room, admin.getId(), "Chỉ quản trị viên (ADMIN) mới có quyền duyệt thành viên."
        );

        RoomDetail targetDetail = roomDetailRepository
                .findByRoomIdAndUserId(room.getId(), request.getTargetUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu tham gia của người dùng này."));

        roomMemberValidator.validatePendingJoinRequest(targetDetail);

        targetDetail.setStatus(request.getStatus());
        if (request.getStatus() == MemberStatusEnum.APPROVED) {
            targetDetail.setRole(MemberRoleEnum.MEMBER);
        }

        RoomDetail savedDetail = roomDetailRepository.save(targetDetail);
        if (request.getStatus() == MemberStatusEnum.APPROVED) {
            roomMemberCacheService.syncRoomMembers(room.getId());
        }

        roomNotificationHelper.notifyJoinRequestDecision(room, admin, savedDetail.getUser(), request.getStatus());
        return roomMapper.toRoomMemberResponse(savedDetail);
    }
}
