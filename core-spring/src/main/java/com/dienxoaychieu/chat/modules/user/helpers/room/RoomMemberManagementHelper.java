package com.dienxoaychieu.chat.modules.user.helpers.room;

import com.dienxoaychieu.chat.core.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.core.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.core.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.core.broker.RedisPresenceService;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.user.helpers.room.RoomNotificationHelper;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Hỗ trợ kiểm tra quyền admin, mời/xóa thành viên và đồng bộ thành viên lên Redis
@Component
@RequiredArgsConstructor
public class RoomMemberManagementHelper {

    private final RoomDetailRepository roomDetailRepository;
    private final BaseRoomService baseRoomService;
    private final BaseUserService userQueryService;
    private final RoomNotificationHelper roomNotificationHelper;
    private final RedisPresenceService redisPresenceService;

    // Kiểm tra phòng là nhóm và người thực hiện phải là ADMIN đang hoạt động
    public RoomDetail validateGroupAdmin(Room room, Long userId, String actionForbiddenMessage) {
        if (room.getType() != RoomTypeEnum.GROUP) {
            throw new BadRequestException("Tính năng này chỉ áp dụng cho phòng chat nhóm.");
        }
        RoomDetail member = baseRoomService.findMemberDetail(room.getId(), userId);
        if (member.getRole() != MemberRoleEnum.ADMIN) {
            throw new ForbiddenException(actionForbiddenMessage);
        }
        return member;
    }

    // 1. Gửi lời mời vào nhóm (chưa thêm thành viên ngay, đợi đối phương đồng ý)
    public List<RoomDetail> inviteMembers(Room room, User currentUser, List<Long> addMemberIds) {
        Set<Long> inviteIds = toIdSet(addMemberIds);
        if (inviteIds.isEmpty()) {
            throw new BadRequestException("Danh sách thành viên cần mời không được trống.");
        }

        List<RoomDetail> currentDetails = roomDetailRepository.findAllByRoomIdWithUser(room.getId());
        Set<Long> existingUserIds = currentDetails.stream()
                .map(detail -> detail.getUser().getId())
                .collect(Collectors.toSet());

        Set<Long> newInviteIds = inviteIds.stream()
                .filter(userId -> !existingUserIds.contains(userId))
                .collect(Collectors.toSet());

        if (newInviteIds.isEmpty()) {
            throw new BadRequestException("Tất cả người dùng được chọn đã là thành viên của nhóm.");
        }

        List<User> invitedUsers = userQueryService.findAllByIds(newInviteIds);
        roomNotificationHelper.sendGroupInvites(room, currentUser, invitedUsers);

        return currentDetails;
    }

    // 2. Xóa thành viên khỏi nhóm hoặc tự rời nhóm
    public List<RoomDetail> removeMembers(
            Room room,
            User currentUser,
            RoomDetail currentMember,
            List<Long> removeMemberIds
    ) {
        Set<Long> removeIds = toIdSet(removeMemberIds);
        if (removeIds.isEmpty()) {
            throw new BadRequestException("Danh sách thành viên cần xóa không được trống.");
        }

        validateCanRemoveOthers(removeIds, currentUser.getId(), currentMember.getRole());
        validateAdminCanLeave(room.getId(), currentUser.getId(), currentMember.getRole(), removeIds);

        List<User> removedUsers = roomDetailRepository.findAllByRoomIdWithUser(room.getId()).stream()
                .map(RoomDetail::getUser)
                .filter(user -> removeIds.contains(user.getId()) && !user.getId().equals(currentUser.getId()))
                .toList();

        removeIds.forEach(userId ->
                roomDetailRepository.deleteByRoomIdAndUserIdAndStatus(room.getId(), userId, MemberStatusEnum.APPROVED)
        );
        redisPresenceService.syncRoomMembers(room.getId());
        roomNotificationHelper.notifyMembersRemoved(room, currentUser, removedUsers);

        return roomDetailRepository.findAllByRoomIdWithUser(room.getId());
    }

    // 3. Thêm hoặc cập nhật thành viên vào nhóm ở trạng thái đã duyệt (APPROVED) và đồng bộ Redis
    public RoomDetail upsertMemberWithStatus(Room room, User user, MemberStatusEnum targetStatus) {
        RoomDetail detail = roomDetailRepository.findByRoomIdAndUserId(room.getId(), user.getId())
                .orElseGet(() -> RoomDetail.builder()
                        .room(room)
                        .user(user)
                        .role(MemberRoleEnum.MEMBER)
                        .build());

        detail.setStatus(targetStatus);
        if (targetStatus == MemberStatusEnum.APPROVED && detail.getRole() == null) {
            detail.setRole(MemberRoleEnum.MEMBER);
        }

        RoomDetail saved = roomDetailRepository.save(detail);
        if (targetStatus == MemberStatusEnum.APPROVED) {
            redisPresenceService.syncRoomMembers(room.getId());
        }
        return saved;
    }

    // 4. Thêm thành viên vào nhóm sau khi đồng ý lời mời & gửi thông báo cho người mời
    public void acceptGroupInvite(Room room, User currentUser, User inviter) {
        boolean alreadyApproved = roomDetailRepository.existsByRoomIdAndUserIdAndStatus(
                room.getId(), currentUser.getId(), MemberStatusEnum.APPROVED
        );

        if (!alreadyApproved) {
            upsertMemberWithStatus(room, currentUser, MemberStatusEnum.APPROVED);
        }

        if (inviter != null && !inviter.getId().equals(currentUser.getId())) {
            roomNotificationHelper.notifyGroupInviteAccepted(room, currentUser, inviter);
        }
    }

    private Set<Long> toIdSet(List<Long> ids) {
        return ids == null ? new HashSet<>() : new HashSet<>(ids);
    }

    private void validateCanRemoveOthers(Set<Long> removeIds, Long currentUserId, MemberRoleEnum currentRole) {
        boolean removingOthers = removeIds.stream().anyMatch(userId -> !userId.equals(currentUserId));
        if (removingOthers && currentRole != MemberRoleEnum.ADMIN) {
            throw new BadRequestException("Chỉ quản trị viên (ADMIN) mới có quyền xóa thành viên khác khỏi nhóm.");
        }
    }

    private void validateAdminCanLeave(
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
}
