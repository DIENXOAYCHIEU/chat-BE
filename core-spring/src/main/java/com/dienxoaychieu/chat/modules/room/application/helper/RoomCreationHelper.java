package com.dienxoaychieu.chat.modules.room.application.helper;

import com.dienxoaychieu.chat.modules.room.api.mapper.RoomMapper;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomCreateRequest;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomResponse;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomRepository;
import com.dienxoaychieu.chat.modules.room.domain.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Hỗ trợ tạo hoặc tìm phòng chat 1-1 và khởi tạo nhóm chat mới
@Component
@RequiredArgsConstructor
public class RoomCreationHelper {

    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final UserQueryService userQueryService;
    private final RoomMapper roomMapper;
    private final RoomCreationValidator roomCreationValidator;

    public RoomResponse create(RoomCreateRequest request, User creator) {
        Set<Long> memberIds = normalizeMemberIds(request, creator.getId());
        roomCreationValidator.validate(request, memberIds);

        Optional<RoomResponse> existingRoom = findExistingPrivateRoom(request, creator.getId(), memberIds);
        if (existingRoom.isPresent()) {
            return existingRoom.get();
        }

        return createNewRoom(request, creator, memberIds);
    }

    private Set<Long> normalizeMemberIds(RoomCreateRequest request, Long creatorId) {
        Set<Long> memberIds = request.getMemberIds() == null
                ? new HashSet<>()
                : new HashSet<>(request.getMemberIds());
        memberIds.remove(creatorId);
        return memberIds;
    }

    private Optional<RoomResponse> findExistingPrivateRoom(
            RoomCreateRequest request,
            Long creatorId,
            Set<Long> memberIds
    ) {
        if (request.getType() != RoomTypeEnum.PRIVATE) {
            return Optional.empty();
        }

        Long targetUserId = memberIds.iterator().next();
        return roomRepository.findPrivateRoomBetweenUsers(creatorId, targetUserId, RoomTypeEnum.PRIVATE)
                .map(room -> {
                    List<RoomDetail> details = roomDetailRepository.findAllByRoomIdWithUser(room.getId());
                    return roomMapper.toRoomResponse(room, details, creatorId);
                });
    }

    private RoomResponse createNewRoom(RoomCreateRequest request, User creator, Set<Long> memberIds) {
        List<User> invitedUsers = userQueryService.findAllByIds(memberIds);
        Room room = roomMapper.toRoomEntity(request);
        room.setName(resolveRoomName(request));

        List<RoomDetail> roomDetails = buildRoomDetails(room, creator, invitedUsers, request.getType());
        room.setRoomDetails(roomDetails);
        Room savedRoom = roomRepository.save(room);

        return roomMapper.toRoomResponse(savedRoom, roomDetails, creator.getId());
    }

    private String resolveRoomName(RoomCreateRequest request) {
        return request.getType() == RoomTypeEnum.GROUP ? request.getName().trim() : null;
    }

    private List<RoomDetail> buildRoomDetails(
            Room room,
            User creator,
            List<User> invitedUsers,
            RoomTypeEnum roomType
    ) {
        List<RoomDetail> details = new ArrayList<>();
        details.add(buildCreatorDetail(room, creator, roomType));
        invitedUsers.stream()
                .map(user -> buildMemberDetail(room, user))
                .forEach(details::add);
        return details;
    }

    private RoomDetail buildCreatorDetail(Room room, User creator, RoomTypeEnum roomType) {
        MemberRoleEnum role = roomType == RoomTypeEnum.GROUP
                ? MemberRoleEnum.ADMIN
                : MemberRoleEnum.MEMBER;
        return RoomDetail.builder()
                .room(room)
                .user(creator)
                .role(role)
                .build();
    }

    private RoomDetail buildMemberDetail(Room room, User member) {
        return RoomDetail.builder()
                .room(room)
                .user(member)
                .role(MemberRoleEnum.MEMBER)
                .build();
    }
}
