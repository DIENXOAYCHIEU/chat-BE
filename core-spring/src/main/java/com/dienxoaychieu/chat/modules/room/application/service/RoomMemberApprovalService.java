package com.dienxoaychieu.chat.modules.room.application.service;

import com.dienxoaychieu.chat.modules.room.api.mapper.RoomMapper;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomMemberApprovalRequest;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.room.event.RoomMembersChangedEvent;
import org.springframework.context.ApplicationEventPublisher;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomLockValidator;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomMemberValidator;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomNotificationHelper;

// Duyệt hoặc từ chối yêu cầu tham gia nhóm qua link mời
@Service("roomMemberApprovalService")
@RequiredArgsConstructor
public class RoomMemberApprovalService implements UpdateUseCase<RoomMemberResponse, RoomMemberApprovalRequest> {

    private final RoomDetailRepository roomDetailRepository;
    private final RoomQueryService baseRoomService;
    private final UserQueryService baseUserService;
    private final RoomMemberValidator roomMemberValidator;
    private final RoomNotificationHelper roomNotificationHelper;
    private final ApplicationEventPublisher eventPublisher;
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
            eventPublisher.publishEvent(new RoomMembersChangedEvent(room.getId()));
        }

        roomNotificationHelper.notifyJoinRequestDecision(room, admin, savedDetail.getUser(), request.getStatus());
        return roomMapper.toRoomMemberResponse(savedDetail);
    }
}
