package com.dienxoaychieu.chat.modules.user.services.room.member;

import com.dienxoaychieu.chat.modules.user.validators.RoomLockValidator;
import com.dienxoaychieu.chat.core.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.core.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.broker.RedisPresenceService;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomMemberApprovalRequest;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.user.mappers.RoomMapper;
import com.dienxoaychieu.chat.modules.user.helpers.room.RoomMemberManagementHelper;
import com.dienxoaychieu.chat.modules.user.helpers.room.RoomNotificationHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Duyệt hoặc từ chối yêu cầu tham gia nhóm qua link mời
@Service("roomMemberApprovalService")
@RequiredArgsConstructor
public class RoomMemberApprovalService implements IUpdate<RoomMemberResponse, RoomMemberApprovalRequest> {

    private final RoomDetailRepository roomDetailRepository;
    private final BaseRoomService baseRoomService;
    private final BaseUserService baseUserService;
    private final RoomMemberManagementHelper memberManagementHelper;
    private final RoomNotificationHelper roomNotificationHelper;
    private final RedisPresenceService redisPresenceService;
    private final RoomMapper roomMapper;
    private final RoomLockValidator roomLockValidator;

    // Duyệt hoặc từ chối yêu cầu tham gia nhóm đang nằm trong hàng đợi chờ (chỉ ADMIN)
    @Override
    @Transactional
    public RoomMemberResponse update(RoomMemberApprovalRequest request) {
        if (request.getStatus() != MemberStatusEnum.APPROVED && request.getStatus() != MemberStatusEnum.REJECTED) {
            throw new BadRequestException("Trạng thái xử lý chỉ chấp nhận APPROVED hoặc REJECTED.");
        }

        User admin = baseUserService.getCurrentUser();
        Room room = baseRoomService.findEntityById(request.getRoomId());

        roomLockValidator.validate(room);
        memberManagementHelper.validateGroupAdmin(
                room, admin.getId(), "Chỉ quản trị viên (ADMIN) mới có quyền duyệt thành viên."
        );

        RoomDetail targetDetail = roomDetailRepository
                .findByRoomIdAndUserId(room.getId(), request.getTargetUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy yêu cầu tham gia của người dùng này."));

        if (targetDetail.getStatus() != MemberStatusEnum.PENDING) {
            throw new BadRequestException("Yêu cầu tham gia này đã được xử lý trước đó.");
        }

        targetDetail.setStatus(request.getStatus());
        if (request.getStatus() == MemberStatusEnum.APPROVED) {
            targetDetail.setRole(MemberRoleEnum.MEMBER);
        }

        RoomDetail savedDetail = roomDetailRepository.save(targetDetail);
        if (request.getStatus() == MemberStatusEnum.APPROVED) {
            redisPresenceService.syncRoomMembers(room.getId());
        }

        roomNotificationHelper.notifyJoinRequestDecision(room, admin, savedDetail.getUser(), request.getStatus());
        return roomMapper.toRoomMemberResponse(savedDetail);
    }
}
