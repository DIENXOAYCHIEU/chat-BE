package com.dienxoaychieu.chat.modules.room.application.service;

import com.dienxoaychieu.chat.modules.message.application.service.MessageQueryService;
import com.dienxoaychieu.chat.modules.notification.application.helper.NotificationMessageHelper;
import com.dienxoaychieu.chat.modules.room.api.mapper.RoomMapper;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateLastMsgDtRequest;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Cập nhật mốc tin nhắn đã đọc cuối cùng của thành viên trong phòng
@Service("roomUpdateLastMsgDtService")
@RequiredArgsConstructor
public class RoomUpdateLastMsgDtService implements UpdateUseCase<RoomMemberResponse, RoomUpdateLastMsgDtRequest> {

    private final RoomDetailRepository roomDetailRepository;
    private final MessageQueryService messageQueryService;
    private final RoomQueryService roomQueryService;
    private final UserQueryService userQueryService;
    private final RoomMapper roomMapper;
    private final NotificationMessageHelper notificationMessageHelper;

    @Override
    @Transactional
    public RoomMemberResponse update(RoomUpdateLastMsgDtRequest request) {
        User currentUser = userQueryService.getCurrentUser();

        if (!messageQueryService.existsInRoom(request.getLastReadMessageId(), request.getRoomId())) {
            throw new BadRequestException("Tin nhắn không tồn tại trong phòng chat này.");
        }

        RoomDetail memberDetail = roomQueryService.findMemberDetail(request.getRoomId(), currentUser.getId());

        int updatedRows = roomDetailRepository.updateLastReadMessageIdIfNewer(
                request.getRoomId(),
                currentUser.getId(),
                request.getLastReadMessageId()
        );

        if (updatedRows > 0) {
            memberDetail.setLastReadMessageId(request.getLastReadMessageId());
        }
        notificationMessageHelper.markRoomMessagesAsRead(currentUser, request.getRoomId());

        return roomMapper.toRoomMemberResponse(memberDetail);
    }
}
