package com.dienxoaychieu.chat.services.user.room;

import com.dienxoaychieu.chat.dtos.room.RoomMemberResponse;
import com.dienxoaychieu.chat.dtos.room.RoomUpdateLastMsgDtRequest;
import com.dienxoaychieu.chat.entities.RoomDetail;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.interfaces.IQueryMessage;
import com.dienxoaychieu.chat.interfaces.IQueryRoom;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.interfaces.IUpdate;
import com.dienxoaychieu.chat.mappers.user.RoomMapper;
import com.dienxoaychieu.chat.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.services.user.notification.helper.NotificationMessageHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("roomUpdateLastMsgDtService")
@RequiredArgsConstructor
public class RoomUpdateLastMsgDtService implements IUpdate<RoomMemberResponse, RoomUpdateLastMsgDtRequest> {

    private final RoomDetailRepository roomDetailRepository;
    private final IQueryMessage messageQueryService;
    private final IQueryRoom roomQueryService;
    private final IQueryUser userQueryService;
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
