package com.dienxoaychieu.chat.modules.room.application.service;

import com.dienxoaychieu.chat.modules.room.api.mapper.RoomMapper;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateLastMsgRequest;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomRepository;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Collections;

// Cập nhật ID tin nhắn cuối cùng của phòng chat
@Service("roomUpdateLastMsgService")
@RequiredArgsConstructor
public class RoomUpdateLastMsgService implements UpdateUseCase<RoomResponse, RoomUpdateLastMsgRequest> {

    private final RoomRepository roomRepository;
    private final RoomQueryService roomQueryService;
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
