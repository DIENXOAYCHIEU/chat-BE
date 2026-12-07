package com.dienxoaychieu.chat.modules.user.services.room;

import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.repositories.RoomRepository;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomUpdateNameRequest;
import com.dienxoaychieu.chat.modules.user.mappers.RoomMapper;
import com.dienxoaychieu.chat.modules.user.validators.RoomMemberValidator;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Đổi tên phòng chat nhóm
@Service("roomUpdateNameService")
@RequiredArgsConstructor
public class RoomUpdateNameService implements IUpdate<RoomResponse, RoomUpdateNameRequest> {

    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final RoomQueryService roomQueryService;
    private final BaseUserService userQueryService;
    private final RoomMapper roomMapper;
    private final RoomMemberValidator roomMemberValidator;

    @Override
    @Transactional
    public RoomResponse update(RoomUpdateNameRequest request) {
        User currentUser = userQueryService.getCurrentUser();
        Room room = roomQueryService.findEntityById(request.getRoomId());

        roomMemberValidator.validateGroupRoom(room, "Chỉ có thể đổi tên đối với phòng chat nhóm.");

        roomQueryService.validateMemberInRoom(room.getId(), currentUser.getId());

        room.setName(request.getName().trim());
        Room savedRoom = roomRepository.save(room);

        List<RoomDetail> details = roomDetailRepository.findAllByRoomIdWithUser(savedRoom.getId());
        return roomMapper.toRoomResponse(savedRoom, details, currentUser.getId());
    }
}
