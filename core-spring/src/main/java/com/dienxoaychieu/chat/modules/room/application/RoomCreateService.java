package com.dienxoaychieu.chat.modules.room.application;

import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomCreateRequest;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomResponse;
import com.dienxoaychieu.chat.modules.user.application.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.model.User;
import com.dienxoaychieu.chat.common.usecase.CreateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Tạo mới phòng chat 1-1 hoặc phòng chat nhóm
@Service("roomCreateService")
@RequiredArgsConstructor
public class RoomCreateService implements CreateUseCase<RoomResponse, RoomCreateRequest> {

    private final UserQueryService userQueryService;
    private final RoomCreationHelper roomCreationHelper;

    @Override
    @Transactional
    public RoomResponse create(RoomCreateRequest request) {
        User creator = userQueryService.getCurrentUser();
        return roomCreationHelper.create(request, creator);
    }
}
