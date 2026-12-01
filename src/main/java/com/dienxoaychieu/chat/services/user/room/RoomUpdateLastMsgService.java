package com.dienxoaychieu.chat.services.user.room;

import com.dienxoaychieu.chat.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.dtos.room.RoomUpdateLastMsgRequest;
import com.dienxoaychieu.chat.entities.Room;
import com.dienxoaychieu.chat.interfaces.IQueryRoom;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.mappers.user.RoomMapper;
import com.dienxoaychieu.chat.repositories.RoomRepository;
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
