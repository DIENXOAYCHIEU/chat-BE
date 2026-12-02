package com.dienxoaychieu.chat.modules.user.services.room;

import com.dienxoaychieu.chat.modules.user.dtos.room.RoomCreateRequest;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.common.interfaces.ICreate;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.modules.user.services.room.helper.RoomCreationHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("roomCreateService")
@RequiredArgsConstructor
public class RoomCreateService implements ICreate<RoomResponse, RoomCreateRequest> {

    private final IBaseUserService userQueryService;
    private final RoomCreationHelper roomCreationHelper;

    @Override
    @Transactional
    public RoomResponse create(RoomCreateRequest request) {
        User creator = userQueryService.getCurrentUser();
        return roomCreationHelper.create(request, creator);
    }
}
