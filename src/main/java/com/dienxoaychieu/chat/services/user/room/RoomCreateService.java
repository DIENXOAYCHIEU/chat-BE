package com.dienxoaychieu.chat.services.user.room;

import com.dienxoaychieu.chat.dtos.room.RoomCreateRequest;
import com.dienxoaychieu.chat.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.interfaces.ICreate;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.services.user.room.helper.RoomCreationHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("roomCreateService")
@RequiredArgsConstructor
public class RoomCreateService implements ICreate<RoomResponse, RoomCreateRequest> {

    private final IQueryUser userQueryService;
    private final RoomCreationHelper roomCreationHelper;

    @Override
    @Transactional
    public RoomResponse create(RoomCreateRequest request) {
        User creator = userQueryService.getCurrentUser();
        return roomCreationHelper.create(request, creator);
    }
}
