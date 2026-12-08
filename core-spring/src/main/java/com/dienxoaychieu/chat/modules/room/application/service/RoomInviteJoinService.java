package com.dienxoaychieu.chat.modules.room.application.service;

import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomInviteJoinResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomResponse;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomInvite;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomInviteRepository;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.common.usecase.CreateUseCase;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomInviteValidator;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomMemberManagementHelper;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomNotificationHelper;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomResponseHelper;

// Xử lý tham gia nhóm qua link mời (vào thẳng hoặc vào hàng đợi duyệt)
@Service("roomInviteJoinService")
@RequiredArgsConstructor
public class RoomInviteJoinService implements CreateUseCase<RoomInviteJoinResponse, String> {

    private final RoomInviteRepository roomInviteRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final RoomInviteQueryService roomInviteQueryService;
    private final UserQueryService baseUserService;
    private final RoomMemberManagementHelper memberManagementHelper;
    private final RoomNotificationHelper roomNotificationHelper;
    private final RoomResponseHelper roomResponseHelper;
    private final RoomInviteValidator roomInviteValidator;

    // Tham gia phòng chat nhóm qua mã mời (vào thẳng nếu tắt duyệt hoặc vào hàng đợi PENDING nếu bật duyệt)
    @Override
    @Transactional
    public RoomInviteJoinResponse create(String code) {
        User currentUser = baseUserService.getCurrentUser();
        RoomInvite invite = roomInviteQueryService.findValidGroupInviteByCode(code);
        Room room = invite.getRoom();

        roomInviteValidator.validateNotAlreadyMemberOrPending(room.getId(), currentUser.getId());

        int updatedRows = roomInviteRepository.incrementUsedCountIfValid(invite.getId(), LocalDateTime.now());
        if (updatedRows == 0) {
            throw new BadRequestException("Link mời đã hết hạn, hết lượt sử dụng hoặc đã bị thu hồi.");
        }

        if (room.isRequireApproval()) {
            memberManagementHelper.upsertMemberWithStatus(room, currentUser, MemberStatusEnum.PENDING);
            notifyRoomAdmins(room, currentUser);
            return buildJoinResponse(
                    room,
                    MemberStatusEnum.PENDING,
                    "Đã gửi yêu cầu tham gia nhóm, vui lòng chờ quản trị viên duyệt.",
                    null
            );
        }

        memberManagementHelper.upsertMemberWithStatus(room, currentUser, MemberStatusEnum.APPROVED);
        RoomResponse roomResponse = roomResponseHelper.toRoomResponse(room, currentUser.getId());
        return buildJoinResponse(room, MemberStatusEnum.APPROVED, "Tham gia nhóm thành công.", roomResponse);
    }

    // Gửi thông báo đến toàn bộ quản trị viên đang hoạt động trong phòng về yêu cầu mới
    private void notifyRoomAdmins(Room room, User requester) {
        List<User> admins = roomDetailRepository
                .findAllByRoomIdAndRoleAndStatusWithUser(room.getId(), MemberRoleEnum.ADMIN, MemberStatusEnum.APPROVED)
                .stream()
                .map(RoomDetail::getUser)
                .toList();
        roomNotificationHelper.notifyPendingJoinRequest(room, requester, admins);
    }

    // Đóng gói kết quả trả về sau khi sử dụng link mời
    private RoomInviteJoinResponse buildJoinResponse(
            Room room,
            MemberStatusEnum status,
            String message,
            RoomResponse roomResponse
    ) {
        return RoomInviteJoinResponse.builder()
                .roomId(room.getId())
                .roomName(room.getName())
                .avatarUrl(room.getAvatarUrl())
                .status(status)
                .message(message)
                .room(roomResponse)
                .build();
    }
}
