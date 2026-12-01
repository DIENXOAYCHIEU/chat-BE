package com.dienxoaychieu.chat.services.user.room;

import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.dtos.room.RoomMemberResponse;
import com.dienxoaychieu.chat.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.entities.Room;
import com.dienxoaychieu.chat.entities.RoomDetail;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.IQueryRoom;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.mappers.user.RoomMapper;
import com.dienxoaychieu.chat.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.repositories.RoomRepository;
import com.dienxoaychieu.chat.services.user.room.helper.RoomResponseHelper;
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
    private final IQueryUser userQueryService;
    private final RoomMapper roomMapper;
    private final RoomResponseHelper roomResponseHelper;

    public RoomQueryService(
            RoomRepository roomRepository,
            RoomDetailRepository roomDetailRepository,
            IQueryUser userQueryService,
            RoomMapper roomMapper,
            RoomResponseHelper roomResponseHelper
    ) {
        this.roomRepository = roomRepository;
        this.roomDetailRepository = roomDetailRepository;
        this.userQueryService = userQueryService;
        this.roomMapper = roomMapper;
        this.roomResponseHelper = roomResponseHelper;
    }

    @Override
    public Room findEntityById(Long roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng chat với ID: " + roomId));
    }

    @Override
    public RoomDetail findMemberDetail(Long roomId, Long userId) {
        return roomDetailRepository.findByRoomIdAndUserId(roomId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin thành viên trong phòng này."));
    }

    @Override
    public void validateMemberInRoom(Long roomId, Long userId) {
        if (!roomDetailRepository.existsByRoomIdAndUserId(roomId, userId)) {
            throw new BadRequestException("Bạn không có quyền truy cập phòng chat này.");
        }
    }

    @Override
    public RoomResponse getRoomById(Long roomId) {
        User currentUser = userQueryService.getCurrentUser();
        Room room = findEntityById(roomId);

        validateMemberInRoom(roomId, currentUser.getId());

        return roomResponseHelper.toRoomResponse(room, currentUser.getId());
    }

    @Override
    public Page<RoomResponse> getMyRooms(Pageable pageable) {
        User currentUser = userQueryService.getCurrentUser();
        Page<Room> roomPage = roomRepository.findRoomsByUserId(currentUser.getId(), pageable);
        return roomResponseHelper.toRoomResponsePage(roomPage, currentUser.getId());
    }

    @Override
    public Page<RoomResponse> getMyRooms(Pageable pageable, RoomTypeEnum type) {
        User currentUser = userQueryService.getCurrentUser();
        Page<Room> roomPage = roomRepository.findRoomsByUserId(currentUser.getId(), type, pageable);
        return roomResponseHelper.toRoomResponsePage(roomPage, currentUser.getId());
    }

    @Override
    public Page<RoomResponse> searchMyRooms(String keyword, Pageable pageable) {
        User currentUser = userQueryService.getCurrentUser();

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
        User currentUser = userQueryService.getCurrentUser();
        findEntityById(roomId);

        validateMemberInRoom(roomId, currentUser.getId());

        return roomDetailRepository.findAllByRoomIdWithUser(roomId).stream()
                .map(roomMapper::toRoomMemberResponse)
                .toList();
    }
}
