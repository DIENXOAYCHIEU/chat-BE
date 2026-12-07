package com.dienxoaychieu.chat.modules.user.validators;

import com.dienxoaychieu.chat.core.entities.Notification;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.core.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.core.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.core.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.core.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import java.time.LocalDateTime;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Kiểm tra quyền quản trị viên và điều kiện thao tác thành viên trong phòng nhóm
@Component
@RequiredArgsConstructor
public class RoomMemberValidator {

    private final RoomDetailRepository roomDetailRepository;
    private final BaseRoomService baseRoomService;

    public void validateMemberIdsNotEmpty(Set<Long> memberIds, String errorMessage) {
        if (memberIds == null || memberIds.isEmpty()) {
            throw new BadRequestException(errorMessage);
        }
    }

    public void validateGroupRoom(Room room, String errorMessage) {
        if (room.getType() != RoomTypeEnum.GROUP) {
            throw new BadRequestException(errorMessage);
        }
    }

    // Kiểm tra phòng là nhóm và người thực hiện phải là ADMIN đang hoạt động
    public RoomDetail validateGroupAdmin(Room room, Long userId, String actionForbiddenMessage) {
        validateGroupRoom(room, "Tính năng này chỉ áp dụng cho phòng chat nhóm.");
        RoomDetail member = baseRoomService.findMemberDetail(room.getId(), userId);
        if (member.getRole() != MemberRoleEnum.ADMIN) {
            throw new ForbiddenException(actionForbiddenMessage);
        }
        return member;
    }

    public void validateCanRemoveOthers(Set<Long> removeIds, Long currentUserId, MemberRoleEnum currentRole) {
        boolean removingOthers = removeIds.stream().anyMatch(userId -> !userId.equals(currentUserId));
        if (removingOthers && currentRole != MemberRoleEnum.ADMIN) {
            throw new BadRequestException("Chỉ quản trị viên (ADMIN) mới có quyền xóa thành viên khác khỏi nhóm.");
        }
    }

    public void validateAdminCanLeave(
            Long roomId,
            Long currentUserId,
            MemberRoleEnum currentRole,
            Set<Long> removeIds
    ) {
        if (!removeIds.contains(currentUserId) || currentRole != MemberRoleEnum.ADMIN) {
            return;
        }

        long adminCount = roomDetailRepository.countByRoomIdAndRoleAndStatus(
                roomId, MemberRoleEnum.ADMIN, MemberStatusEnum.APPROVED
        );
        long totalMembers = roomDetailRepository.countByRoomIdAndStatus(roomId, MemberStatusEnum.APPROVED);
        if (adminCount <= 1 && totalMembers > 1) {
            throw new BadRequestException(
                    "Bạn là quản trị viên duy nhất, hãy chuyển quyền ADMIN cho người khác trước khi rời nhóm."
            );
        }
    }

    public void validateRoleUpdate(Long roomId, RoomDetail targetMember, MemberRoleEnum newRole) {
        if (targetMember.getRole() == newRole) {
            throw new BadRequestException("Thành viên này hiện đã giữ vai trò " + newRole.name() + ".");
        }
        if (targetMember.getRole() == MemberRoleEnum.ADMIN && newRole == MemberRoleEnum.MEMBER) {
            long adminCount = roomDetailRepository.countByRoomIdAndRoleAndStatus(
                    roomId, MemberRoleEnum.ADMIN, MemberStatusEnum.APPROVED
            );
            if (adminCount <= 1) {
                throw new BadRequestException(
                        "Nhóm phải có ít nhất một quản trị viên (ADMIN). Hãy trao quyền ADMIN cho người khác trước."
                );
            }
        }
    }

    public void validateMuteMember(Long actorId, RoomDetail targetDetail, Boolean isMuted, LocalDateTime mutedUntil) {
        if (actorId.equals(targetDetail.getUser().getId())) {
            throw new BadRequestException("Bạn không thể tự khóa quyền nhắn tin của chính mình.");
        }
        if (targetDetail.getRole() == MemberRoleEnum.ADMIN) {
            throw new BadRequestException("Không thể khóa quyền nhắn tin của quản trị viên khác.");
        }
        if (Boolean.TRUE.equals(isMuted)) {
            validateFutureExpiry(mutedUntil, "Thời hạn mở khóa phải ở tương lai.");
        }
    }

    public void validateFutureExpiry(LocalDateTime until, String errorMessage) {
        if (until != null && until.isBefore(LocalDateTime.now())) {
            throw new BadRequestException(errorMessage);
        }
    }

    public void validateApprovalStatus(MemberStatusEnum status) {
        if (status != MemberStatusEnum.APPROVED && status != MemberStatusEnum.REJECTED) {
            throw new BadRequestException("Trạng thái xử lý chỉ chấp nhận APPROVED hoặc REJECTED.");
        }
    }

    public void validatePendingJoinRequest(RoomDetail targetDetail) {
        if (targetDetail.getStatus() != MemberStatusEnum.PENDING) {
            throw new BadRequestException("Yêu cầu tham gia này đã được xử lý trước đó.");
        }
    }

    public void validateGroupInviteResponse(Notification notification, NotificationStatusEnum status) {
        if (notification.getType() != NotificationTypeEnum.GROUP_INVITE) {
            throw new BadRequestException("Thông báo này không phải là lời mời vào nhóm.");
        }
        if (notification.getStatus() != NotificationStatusEnum.PENDING) {
            throw new BadRequestException("Lời mời tham gia nhóm này đã được xử lý trước đó.");
        }
        if (status != NotificationStatusEnum.ACCEPTED && status != NotificationStatusEnum.REJECTED) {
            throw new BadRequestException("Trạng thái phản hồi không hợp lệ.");
        }
    }
}
