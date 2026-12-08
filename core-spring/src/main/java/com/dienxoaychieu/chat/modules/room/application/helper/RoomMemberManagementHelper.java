package com.dienxoaychieu.chat.modules.room.application.helper;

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
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Hỗ trợ mời/xóa/duyệt thành viên trong phòng và đồng bộ danh sách thành viên lên Redis
@Component
@RequiredArgsConstructor
public class RoomMemberManagementHelper {

    private final RoomDetailRepository roomDetailRepository;
    private final UserQueryService userQueryService;
    private final RoomNotificationHelper roomNotificationHelper;
    private final ApplicationEventPublisher eventPublisher;
    private final RoomMemberValidator roomMemberValidator;

    // 1. Gửi lời mời vào nhóm (chưa thêm thành viên ngay, đợi đối phương đồng ý)
    public List<RoomDetail> inviteMembers(Room room, User currentUser, List<Long> addMemberIds) {
        Set<Long> inviteIds = toIdSet(addMemberIds);
        roomMemberValidator.validateMemberIdsNotEmpty(inviteIds, "Danh sách thành viên cần mời không được trống.");

        List<RoomDetail> currentDetails = roomDetailRepository.findAllByRoomIdWithUser(room.getId());
        Set<Long> newInviteIds = filterNonExistingMemberIds(inviteIds, currentDetails);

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
        roomMemberValidator.validateMemberIdsNotEmpty(removeIds, "Danh sách thành viên cần xóa không được trống.");

        roomMemberValidator.validateCanRemoveOthers(removeIds, currentUser.getId(), currentMember.getRole());
        roomMemberValidator.validateAdminCanLeave(room.getId(), currentUser.getId(), currentMember.getRole(), removeIds);

        List<RoomDetail> currentDetails = roomDetailRepository.findAllByRoomIdWithUser(room.getId());
        List<User> removedUsers = currentDetails.stream()
                .map(RoomDetail::getUser)
                .filter(user -> removeIds.contains(user.getId()) && !user.getId().equals(currentUser.getId()))
                .toList();

        roomDetailRepository.deleteAllByRoomIdAndUserIdsAndStatus(room.getId(), removeIds, MemberStatusEnum.APPROVED);
        eventPublisher.publishEvent(new RoomMembersChangedEvent(room.getId()));
        roomNotificationHelper.notifyMembersRemoved(room, currentUser, removedUsers);

        return currentDetails.stream()
                .filter(detail -> !removeIds.contains(detail.getUser().getId()))
                .toList();
    }

    private Set<Long> filterNonExistingMemberIds(Set<Long> inviteIds, List<RoomDetail> currentDetails) {
        Set<Long> existingUserIds = currentDetails.stream()
                .map(detail -> detail.getUser().getId())
                .collect(Collectors.toSet());

        return inviteIds.stream()
                .filter(userId -> !existingUserIds.contains(userId))
                .collect(Collectors.toSet());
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
            eventPublisher.publishEvent(new RoomMembersChangedEvent(room.getId()));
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
}
