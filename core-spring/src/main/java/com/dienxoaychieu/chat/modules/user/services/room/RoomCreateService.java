package com.dienxoaychieu.chat.modules.user.services.room;

import com.dienxoaychieu.chat.modules.user.dtos.room.RoomCreateRequest;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.ICreate;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.modules.user.helpers.room.RoomCreationHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Tạo mới phòng chat 1-1 hoặc phòng chat nhóm
@Service("roomCreateService")
@RequiredArgsConstructor
public class RoomCreateService implements ICreate<RoomResponse, RoomCreateRequest> {

    private final BaseUserService userQueryService;
    private final RoomCreationHelper roomCreationHelper;

    @Override
    @Transactional
    public RoomResponse create(RoomCreateRequest request) {
        User creator = userQueryService.getCurrentUser();
        return roomCreationHelper.create(request, creator);
    }
}
