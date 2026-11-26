package com.dienxoaychieu.chat.services.room;

import com.dienxoaychieu.chat.dtos.room.RoomMemberResponse;
import com.dienxoaychieu.chat.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.entities.Room;
import com.dienxoaychieu.chat.entities.RoomDetail;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.IQueryMessage;
import com.dienxoaychieu.chat.interfaces.IQueryRoom;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.mappers.RoomMapper;
import com.dienxoaychieu.chat.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.repositories.RoomRepository;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service("roomQueryService")
@Transactional(readOnly = true)
public class RoomQueryService implements IQueryRoom {

    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final IQueryUser userQueryService;
    private final IQueryMessage messageQueryService;
    private final RoomMapper roomMapper;

    public RoomQueryService(
            RoomRepository roomRepository,
            RoomDetailRepository roomDetailRepository,
            IQueryUser userQueryService,
            @Lazy IQueryMessage messageQueryService,
            RoomMapper roomMapper
    ) {
        this.roomRepository = roomRepository;
        this.roomDetailRepository = roomDetailRepository;
        this.userQueryService = userQueryService;
        this.messageQueryService = messageQueryService;
        this.roomMapper = roomMapper;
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

        List<RoomDetail> details = roomDetailRepository.findAllByRoomIdWithUser(roomId);
        Map<Long, Long> unreadMap = messageQueryService.getUnreadCountMapByRoomIds(List.of(roomId), currentUser.getId());

        return roomMapper.toRoomResponse(
                room,
                details,
                currentUser.getId(),
                unreadMap.getOrDefault(roomId, 0L)
        );
    }

    @Override
    public Page<RoomResponse> getMyRooms(Pageable pageable) {
        User currentUser = userQueryService.getCurrentUser();
        Page<Room> roomPage = roomRepository.findRoomsByUserId(currentUser.getId(), pageable);

        List<Long> roomIds = roomPage.getContent().stream()
                .filter(r -> r.getLastMessageId() != null)
                .map(Room::getId)
                .toList();

        Map<Long, Long> unreadCountMap = messageQueryService.getUnreadCountMapByRoomIds(roomIds, currentUser.getId());
        return roomMapper.toRoomResponsePage(roomPage, currentUser.getId(), unreadCountMap);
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

        List<Long> roomIds = roomPage.getContent().stream()
                .filter(r -> r.getLastMessageId() != null)
                .map(Room::getId)
                .toList();

        Map<Long, Long> unreadCountMap = messageQueryService.getUnreadCountMapByRoomIds(roomIds, currentUser.getId());
        return roomMapper.toRoomResponsePage(roomPage, currentUser.getId(), unreadCountMap);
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
