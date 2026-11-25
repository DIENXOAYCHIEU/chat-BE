package com.dienxoaychieu.chat.services.room;

import com.dienxoaychieu.chat.common.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.dtos.room.RoomUpdateMemberRequest;
import com.dienxoaychieu.chat.entities.Room;
import com.dienxoaychieu.chat.entities.RoomDetail;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.IQueryRoom;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.mappers.RoomMapper;
import com.dienxoaychieu.chat.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service("roomUpdateMemberService")
@RequiredArgsConstructor
public class RoomUpdateMemberService implements IUpdate<RoomResponse, RoomUpdateMemberRequest> {

    private final RoomDetailRepository roomDetailRepository;
    private final UserRepository userRepository;
    private final IQueryRoom roomQueryService;
    private final IQueryUser userQueryService;
    private final RoomMapper roomMapper;

    @Override
    @Transactional
    public RoomResponse update(RoomUpdateMemberRequest request) {
        User currentUser = userQueryService.getCurrentUser();
        Room room = roomQueryService.findEntityById(request.getRoomId());

        if (room.getType() != RoomTypeEnum.GROUP) {
            throw new BadRequestException("Không thể thêm hoặc xóa thành viên trong phòng chat cá nhân.");
        }

        RoomDetail currentMember = roomQueryService.findMemberDetail(room.getId(), currentUser.getId());

        Set<Long> addIds = request.getAddMemberIds() != null ? new HashSet<>(request.getAddMemberIds()) : new HashSet<>();
        Set<Long> removeIds = request.getRemoveMemberIds() != null ? new HashSet<>(request.getRemoveMemberIds()) : new HashSet<>();

        if (addIds.isEmpty() && removeIds.isEmpty()) {
            throw new BadRequestException("Danh sách thêm hoặc xóa thành viên không được đồng thời trống.");
        }

        // 1. Xử lý xóa thành viên
        if (!removeIds.isEmpty()) {
            boolean removingOthers = removeIds.stream().anyMatch(id -> !id.equals(currentUser.getId()));
            if (removingOthers && currentMember.getRole() != MemberRoleEnum.ADMIN) {
                throw new BadRequestException("Chỉ quản trị viên (ADMIN) mới có quyền xóa thành viên khác khỏi nhóm.");
            }

            if (removeIds.contains(currentUser.getId()) && currentMember.getRole() == MemberRoleEnum.ADMIN) {
                long adminCount = roomDetailRepository.countByRoomIdAndRole(room.getId(), MemberRoleEnum.ADMIN);
                long totalMembers = roomDetailRepository.countByRoomId(room.getId());
                if (adminCount <= 1 && totalMembers > 1) {
                    throw new BadRequestException("Bạn là quản trị viên duy nhất, hãy chuyển quyền ADMIN cho người khác trước khi rời nhóm.");
                }
            }

            for (Long userIdToRemove : removeIds) {
                roomDetailRepository.deleteByRoomIdAndUserId(room.getId(), userIdToRemove);
            }
        }

        // 2. Xử lý thêm thành viên mới
        if (!addIds.isEmpty()) {
            List<RoomDetail> currentDetails = roomDetailRepository.findAllByRoomIdWithUser(room.getId());
            Set<Long> existingUserIds = currentDetails.stream()
                    .map(d -> d.getUser().getId())
                    .collect(Collectors.toSet());

            Set<Long> newMemberIds = addIds.stream()
                    .filter(id -> !existingUserIds.contains(id))
                    .collect(Collectors.toSet());

            if (!newMemberIds.isEmpty()) {
		        List<User> usersToAdd = userQueryService.findAllByIds(newMemberIds);

                List<RoomDetail> newDetails = usersToAdd.stream()
                        .map(user -> RoomDetail.builder()
                                .room(room)
                                .user(user)
                                .role(MemberRoleEnum.MEMBER)
                                .build())
                        .toList();

                roomDetailRepository.saveAll(newDetails);
            }
        }

        List<RoomDetail> updatedDetails = roomDetailRepository.findAllByRoomIdWithUser(room.getId());
        return roomMapper.toRoomResponse(room, updatedDetails, currentUser.getId());
    }
}
