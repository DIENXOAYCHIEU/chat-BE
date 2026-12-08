package com.dienxoaychieu.chat.modules.room.application;

import com.dienxoaychieu.chat.modules.room.api.mapper.RoomMapper;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateNameRequest;
import com.dienxoaychieu.chat.modules.room.domain.model.Room;
import com.dienxoaychieu.chat.modules.room.domain.model.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomRepository;
import com.dienxoaychieu.chat.modules.user.application.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.model.User;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Đổi tên phòng chat nhóm
@Service("roomUpdateNameService")
@RequiredArgsConstructor
public class RoomUpdateNameService implements UpdateUseCase<RoomResponse, RoomUpdateNameRequest> {

    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final RoomQueryService roomQueryService;
    private final UserQueryService userQueryService;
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
