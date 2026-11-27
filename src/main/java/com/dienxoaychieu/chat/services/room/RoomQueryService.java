package com.dienxoaychieu.chat.services.room;

import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.dtos.message.MessageResponse;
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
import java.util.Objects;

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

        MessageResponse lastMessage = null;
        if (room.getLastMessageId() != null) {
            lastMessage = messageQueryService.getMessageResponseMapByIds(List.of(room.getLastMessageId()))
                    .get(room.getLastMessageId());
        }

        return roomMapper.toRoomResponse(
                room,
                details,
                currentUser.getId(),
                unreadMap.getOrDefault(roomId, 0L),
                lastMessage
        );
    }

    @Override
    public Page<RoomResponse> getMyRooms(Pageable pageable) {
        User currentUser = userQueryService.getCurrentUser();
        Page<Room> roomPage = roomRepository.findRoomsByUserId(currentUser.getId(), pageable);
        return buildRoomResponsePage(roomPage, currentUser.getId());
    }

    @Override
    public Page<RoomResponse> getMyRooms(Pageable pageable, RoomTypeEnum type) {
        User currentUser = userQueryService.getCurrentUser();
        Page<Room> roomPage = roomRepository.findRoomsByUserId(currentUser.getId(), type ,pageable);
        return buildRoomResponsePage(roomPage, currentUser.getId());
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
        return buildRoomResponsePage(roomPage, currentUser.getId());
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

    private Page<RoomResponse> buildRoomResponsePage(Page<Room> roomPage, Long currentUserId) {
        List<Room> roomsWithMessages = roomPage.getContent().stream()
                .filter(r -> r.getLastMessageId() != null)
                .toList();

        List<Long> roomIds = roomsWithMessages.stream()
                .map(Room::getId)
                .toList();

        List<Long> lastMessageIds = roomsWithMessages.stream()
                .map(Room::getLastMessageId)
                .filter(Objects::nonNull)
                .toList();

        Map<Long, Long> unreadCountMap = messageQueryService.getUnreadCountMapByRoomIds(roomIds, currentUserId);
        Map<Long, MessageResponse> lastMessageMap = messageQueryService.getMessageResponseMapByIds(lastMessageIds);

        return roomMapper.toRoomResponsePage(roomPage, currentUserId, unreadCountMap, lastMessageMap);
    }
}
