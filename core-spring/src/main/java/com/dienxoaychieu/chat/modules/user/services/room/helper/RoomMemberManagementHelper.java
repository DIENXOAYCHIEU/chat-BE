package com.dienxoaychieu.chat.modules.user.services.room.helper;

import com.dienxoaychieu.chat.common.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class RoomMemberManagementHelper {

    private final RoomDetailRepository roomDetailRepository;
    private final IBaseUserService userQueryService;
    private final RoomNotificationHelper roomNotificationHelper;

    // 1. Gửi lời mời vào nhóm (chưa lưu vào RoomDetail, đợi đối phương đồng ý)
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

        removeIds.forEach(userId -> roomDetailRepository.deleteByRoomIdAndUserId(room.getId(), userId));
        roomNotificationHelper.notifyMembersRemoved(room, currentUser, removedUsers);

        return roomDetailRepository.findAllByRoomIdWithUser(room.getId());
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

        long adminCount = roomDetailRepository.countByRoomIdAndRole(roomId, MemberRoleEnum.ADMIN);
        long totalMembers = roomDetailRepository.countByRoomId(roomId);
        if (adminCount <= 1 && totalMembers > 1) {
            throw new BadRequestException(
                    "Bạn là quản trị viên duy nhất, hãy chuyển quyền ADMIN cho người khác trước khi rời nhóm."
            );
        }
    }

    // 3. Thêm thành viên vào nhóm sau khi đồng ý lời mời & gửi thông báo cho người mời
    public void acceptGroupInvite(Room room, User currentUser, User inviter) {
        boolean alreadyMember = roomDetailRepository.findAllByRoomIdWithUser(room.getId()).stream()
                .anyMatch(detail -> detail.getUser().getId().equals(currentUser.getId()));

        if (!alreadyMember) {
            RoomDetail newMember = RoomDetail.builder()
                    .room(room)
                    .user(currentUser)
                    .role(MemberRoleEnum.MEMBER)
                    .build();
            roomDetailRepository.save(newMember);
        }

        if (inviter != null && !inviter.getId().equals(currentUser.getId())) {
            roomNotificationHelper.notifyGroupInviteAccepted(room, currentUser, inviter);
        }
    }

}
