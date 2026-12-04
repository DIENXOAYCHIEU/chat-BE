package com.dienxoaychieu.chat.modules.user.services.room.invite;

import com.dienxoaychieu.chat.core.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.core.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.core.interfaces.ICreate;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.RoomInvite;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.repositories.RoomInviteRepository;
import com.dienxoaychieu.chat.modules.user.dtos.room.invite.RoomInviteJoinResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.modules.user.services.room.invite.RoomInviteQueryService;
import com.dienxoaychieu.chat.modules.user.helpers.room.RoomMemberManagementHelper;
import com.dienxoaychieu.chat.modules.user.helpers.room.RoomNotificationHelper;
import com.dienxoaychieu.chat.modules.user.helpers.room.RoomResponseHelper;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xử lý tham gia nhóm qua link mời (vào thẳng hoặc vào hàng đợi duyệt)
@Service("roomInviteJoinService")
@RequiredArgsConstructor
public class RoomInviteJoinService implements ICreate<RoomInviteJoinResponse, String> {

    private final RoomInviteRepository roomInviteRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final RoomInviteQueryService roomInviteQueryService;
    private final BaseUserService baseUserService;
    private final RoomMemberManagementHelper memberManagementHelper;
    private final RoomNotificationHelper roomNotificationHelper;
    private final RoomResponseHelper roomResponseHelper;

    // Tham gia phòng chat nhóm qua mã mời (vào thẳng nếu tắt duyệt hoặc vào hàng đợi PENDING nếu bật duyệt)
    @Override
    @Transactional
    public RoomInviteJoinResponse create(String code) {
        User currentUser = baseUserService.getCurrentUser();
        RoomInvite invite = roomInviteQueryService.findValidGroupInviteByCode(code);
        Room room = invite.getRoom();

        validateNotAlreadyMemberOrPending(room.getId(), currentUser.getId());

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

    // Kiểm tra người dùng chưa phải thành viên chính thức và chưa có yêu cầu đang chờ duyệt
    private void validateNotAlreadyMemberOrPending(Long roomId, Long userId) {
        Optional<RoomDetail> existingDetail = roomDetailRepository.findByRoomIdAndUserId(roomId, userId);
        if (existingDetail.isEmpty()) {
            return;
        }

        MemberStatusEnum status = existingDetail.get().getStatus();
        if (status == MemberStatusEnum.APPROVED) {
            throw new BadRequestException("Bạn đã là thành viên của nhóm này rồi.");
        }
        if (status == MemberStatusEnum.PENDING) {
            throw new BadRequestException("Yêu cầu tham gia của bạn đang chờ quản trị viên duyệt.");
        }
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
