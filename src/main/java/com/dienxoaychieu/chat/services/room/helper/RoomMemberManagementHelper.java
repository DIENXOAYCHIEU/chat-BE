package com.dienxoaychieu.chat.services.room.helper;

import com.dienxoaychieu.chat.common.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.dtos.room.RoomUpdateMemberRequest;
import com.dienxoaychieu.chat.entities.Room;
import com.dienxoaychieu.chat.entities.RoomDetail;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.repositories.RoomDetailRepository;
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
    private final IQueryUser userQueryService;

    public List<RoomDetail> updateMembers(
            Room room,
            User currentUser,
            RoomDetail currentMember,
            RoomUpdateMemberRequest request
    ) {
        Set<Long> addIds = toIdSet(request.getAddMemberIds());
        Set<Long> removeIds = toIdSet(request.getRemoveMemberIds());
        validateChangesPresent(addIds, removeIds);

        removeMembers(room.getId(), currentUser.getId(), currentMember.getRole(), removeIds);
        addMembers(room, addIds);

        return roomDetailRepository.findAllByRoomIdWithUser(room.getId());
    }

    private Set<Long> toIdSet(List<Long> ids) {
        return ids == null ? new HashSet<>() : new HashSet<>(ids);
    }

    private void validateChangesPresent(Set<Long> addIds, Set<Long> removeIds) {
        if (addIds.isEmpty() && removeIds.isEmpty()) {
            throw new BadRequestException("Danh sách thêm hoặc xóa thành viên không được đồng thời trống.");
        }
    }

    private void removeMembers(Long roomId, Long currentUserId, MemberRoleEnum currentRole, Set<Long> removeIds) {
        if (removeIds.isEmpty()) {
            return;
        }

        validateCanRemoveOthers(removeIds, currentUserId, currentRole);
        validateAdminCanLeave(roomId, currentUserId, currentRole, removeIds);
        removeIds.forEach(userId -> roomDetailRepository.deleteByRoomIdAndUserId(roomId, userId));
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

    private void addMembers(Room room, Set<Long> addIds) {
        if (addIds.isEmpty()) {
            return;
        }

        Set<Long> existingUserIds = roomDetailRepository.findAllByRoomIdWithUser(room.getId()).stream()
                .map(detail -> detail.getUser().getId())
                .collect(Collectors.toSet());
        Set<Long> newMemberIds = addIds.stream()
                .filter(userId -> !existingUserIds.contains(userId))
                .collect(Collectors.toSet());
        if (newMemberIds.isEmpty()) {
            return;
        }

        List<RoomDetail> newDetails = userQueryService.findAllByIds(newMemberIds).stream()
                .map(user -> buildMemberDetail(room, user))
                .toList();
        roomDetailRepository.saveAll(newDetails);
    }

    private RoomDetail buildMemberDetail(Room room, User user) {
        return RoomDetail.builder()
                .room(room)
                .user(user)
                .role(MemberRoleEnum.MEMBER)
                .build();
    }
}
