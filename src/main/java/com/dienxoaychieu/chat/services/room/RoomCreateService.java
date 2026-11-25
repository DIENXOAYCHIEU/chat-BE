package com.dienxoaychieu.chat.services.room;

import com.dienxoaychieu.chat.common.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.dtos.room.RoomCreateRequest;
import com.dienxoaychieu.chat.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.entities.Room;
import com.dienxoaychieu.chat.entities.RoomDetail;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.ICreate;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.mappers.RoomMapper;
import com.dienxoaychieu.chat.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.repositories.RoomRepository;
import com.dienxoaychieu.chat.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service("roomCreateService")
@RequiredArgsConstructor
public class RoomCreateService implements ICreate<RoomResponse, RoomCreateRequest> {

    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final UserRepository userRepository;
    private final IQueryUser userQueryService;
    private final RoomMapper roomMapper;

    @Override
    @Transactional
    public RoomResponse create(RoomCreateRequest request) {
        User creator = userQueryService.getCurrentUser();
        Long creatorId = creator.getId();

        Set<Long> uniqueMemberIds = request.getMemberIds() != null
                ? new HashSet<>(request.getMemberIds())
                : new HashSet<>();
        uniqueMemberIds.remove(creatorId);

        if (request.getType() == RoomTypeEnum.PRIVATE) {
            if (uniqueMemberIds.size() != 1) {
                throw new BadRequestException("Phòng chat cá nhân (PRIVATE) phải có đúng 1 thành viên khác.");
            }

            Long targetUserId = uniqueMemberIds.iterator().next();

            Optional<Room> existingRoom = roomRepository.findPrivateRoomBetweenUsers(
                    creatorId,
                    targetUserId,
                    RoomTypeEnum.PRIVATE
            );

            if (existingRoom.isPresent()) {
                List<RoomDetail> existingDetails = roomDetailRepository.findAllByRoomIdWithUser(existingRoom.get().getId());
                return roomMapper.toRoomResponse(existingRoom.get(), existingDetails, creatorId);
            }
        } else if (request.getType() == RoomTypeEnum.GROUP) {
            if (request.getName() == null || request.getName().trim().isEmpty()) {
                throw new BadRequestException("Tên nhóm không được để trống khi tạo phòng nhóm.");
            }
        }

        List<User> invitedUsers = userQueryService.findAllByIds(uniqueMemberIds);

        Room room = roomMapper.toRoomEntity(request);
        room.setName(request.getType() == RoomTypeEnum.GROUP ? request.getName().trim() : null);

        List<RoomDetail> roomDetails = new ArrayList<>();
        RoomDetail creatorDetail = RoomDetail.builder()
                .room(room)
                .user(creator)
                .role(request.getType() == RoomTypeEnum.GROUP ? MemberRoleEnum.ADMIN : MemberRoleEnum.MEMBER)
                .build();
        roomDetails.add(creatorDetail);

        for (User member : invitedUsers) {
            RoomDetail memberDetail = RoomDetail.builder()
                    .room(room)
                    .user(member)
                    .role(MemberRoleEnum.MEMBER)
                    .build();
            roomDetails.add(memberDetail);
        }

        room.setRoomDetails(roomDetails);
        Room savedRoom = roomRepository.save(room);

        return roomMapper.toRoomResponse(savedRoom, roomDetails, creatorId);
    }
}
