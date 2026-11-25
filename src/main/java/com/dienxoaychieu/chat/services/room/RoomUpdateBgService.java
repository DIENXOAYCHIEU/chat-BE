package com.dienxoaychieu.chat.services.room;

import com.dienxoaychieu.chat.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.dtos.room.RoomUpdateBgRequest;
import com.dienxoaychieu.chat.entities.Room;
import com.dienxoaychieu.chat.entities.RoomDetail;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.interfaces.IQueryRoom;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.mappers.RoomMapper;
import com.dienxoaychieu.chat.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.repositories.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service("roomUpdateBgService")
@RequiredArgsConstructor
public class RoomUpdateBgService implements IUpdate<RoomResponse, RoomUpdateBgRequest> {

    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final IQueryRoom roomQueryService;
    private final IQueryUser userQueryService;
    private final RoomMapper roomMapper;

    @Override
    @Transactional
    public RoomResponse update(RoomUpdateBgRequest request) {
        User currentUser = userQueryService.getCurrentUser();
        Room room = roomQueryService.findEntityById(request.getRoomId());

        roomQueryService.validateMemberInRoom(room.getId(), currentUser.getId());

        room.setBgUrl(request.getBgUrl().trim());
        Room savedRoom = roomRepository.save(room);

        List<RoomDetail> details = roomDetailRepository.findAllByRoomIdWithUser(savedRoom.getId());
        return roomMapper.toRoomResponse(savedRoom, details, currentUser.getId());
    }
}
