package com.dienxoaychieu.chat.modules.user.services.room;

import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomUpdateLastMsgRequest;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.modules.user.interfaces.IQueryRoom;
import com.dienxoaychieu.chat.common.interfaces.IUpdate;
import com.dienxoaychieu.chat.modules.user.mappers.RoomMapper;
import com.dienxoaychieu.chat.core.repositories.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collections;

@Service("roomUpdateLastMsgService")
@RequiredArgsConstructor
public class RoomUpdateLastMsgService implements IUpdate<RoomResponse, RoomUpdateLastMsgRequest> {

    private final RoomRepository roomRepository;
    private final IQueryRoom roomQueryService;
    private final RoomMapper roomMapper;

    @Override
    @Transactional
    public RoomResponse update(RoomUpdateLastMsgRequest request) {
        Room room = roomQueryService.findEntityById(request.getRoomId());

        int updatedRows = roomRepository.updateLastMessageIdIfNewer(
                request.getRoomId(),
                request.getLastMessageId()
        );

        if (updatedRows > 0) {
            room.setLastMessageId(request.getLastMessageId());
        }

        return roomMapper.toRoomResponse(room, Collections.emptyList(), null);
    }
}
