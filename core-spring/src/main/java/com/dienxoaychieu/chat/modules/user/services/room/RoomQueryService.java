package com.dienxoaychieu.chat.modules.user.services.room;

import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IBaseRoomService;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.repositories.RoomRepository;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.modules.user.interfaces.IQueryRoom;
import com.dienxoaychieu.chat.modules.user.mappers.RoomMapper;
import com.dienxoaychieu.chat.modules.user.services.room.helper.RoomResponseHelper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service("roomQueryService")
@Transactional(readOnly = true)
public class RoomQueryService implements IQueryRoom {

    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final IBaseRoomService baseRoomService;
    private final IBaseUserService baseUserService;
    private final RoomMapper roomMapper;
    private final RoomResponseHelper roomResponseHelper;

    public RoomQueryService(
            RoomRepository roomRepository,
            RoomDetailRepository roomDetailRepository,
            IBaseRoomService baseRoomService,
            IBaseUserService baseUserService,
            RoomMapper roomMapper,
            RoomResponseHelper roomResponseHelper
    ) {
        this.roomRepository = roomRepository;
        this.roomDetailRepository = roomDetailRepository;
        this.baseRoomService = baseRoomService;
        this.baseUserService = baseUserService;
        this.roomMapper = roomMapper;
        this.roomResponseHelper = roomResponseHelper;
    }

    @Override
    public Room findEntityById(Long roomId) {
        return baseRoomService.findEntityById(roomId);
    }

    @Override
    public RoomDetail findMemberDetail(Long roomId, Long userId) {
        return baseRoomService.findMemberDetail(roomId, userId);
    }

    @Override
    public void validateMemberInRoom(Long roomId, Long userId) {
        baseRoomService.validateMemberInRoom(roomId, userId);
    }

    @Override
    public RoomResponse getRoomById(Long roomId) {
        User currentUser = baseUserService.getCurrentUser();
        Room room = findEntityById(roomId);

        validateMemberInRoom(roomId, currentUser.getId());

        return roomResponseHelper.toRoomResponse(room, currentUser.getId());
    }

    @Override
    public Page<RoomResponse> getMyRooms(Pageable pageable) {
        User currentUser = baseUserService.getCurrentUser();
        Page<Room> roomPage = roomRepository.findRoomsByUserId(currentUser.getId(), pageable);
        return roomResponseHelper.toRoomResponsePage(roomPage, currentUser.getId());
    }

    @Override
    public Page<RoomResponse> getMyRooms(Pageable pageable, RoomTypeEnum type) {
        User currentUser = baseUserService.getCurrentUser();
        Page<Room> roomPage = roomRepository.findRoomsByUserId(currentUser.getId(), type, pageable);
        return roomResponseHelper.toRoomResponsePage(roomPage, currentUser.getId());
    }

    @Override
    public Page<RoomResponse> searchMyRooms(String keyword, Pageable pageable) {
        User currentUser = baseUserService.getCurrentUser();

        if (keyword == null || keyword.trim().isEmpty()) {
            return getMyRooms(pageable);
        }

        Page<Room> roomPage = roomRepository.searchUserRoomsByName(
                currentUser.getId(),
                keyword.trim(),
                pageable
        );
        return roomResponseHelper.toRoomResponsePage(roomPage, currentUser.getId());
    }

    @Override
    public List<RoomMemberResponse> getRoomMembers(Long roomId) {
        User currentUser = baseUserService.getCurrentUser();
        findEntityById(roomId);

        validateMemberInRoom(roomId, currentUser.getId());

        return roomDetailRepository.findAllByRoomIdWithUser(roomId).stream()
                .map(roomMapper::toRoomMemberResponse)
                .toList();
    }
}
