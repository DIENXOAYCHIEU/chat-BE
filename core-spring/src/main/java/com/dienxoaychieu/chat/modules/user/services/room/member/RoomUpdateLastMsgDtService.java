package com.dienxoaychieu.chat.modules.user.services.room.member;

import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomUpdateLastMsgDtRequest;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.modules.user.services.message.MessageQueryService;
import com.dienxoaychieu.chat.modules.user.services.room.RoomQueryService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.modules.user.mappers.RoomMapper;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.user.helpers.notification.NotificationMessageHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Cập nhật mốc tin nhắn đã đọc cuối cùng của thành viên trong phòng
@Service("roomUpdateLastMsgDtService")
@RequiredArgsConstructor
public class RoomUpdateLastMsgDtService implements IUpdate<RoomMemberResponse, RoomUpdateLastMsgDtRequest> {

    private final RoomDetailRepository roomDetailRepository;
    private final MessageQueryService messageQueryService;
    private final RoomQueryService roomQueryService;
    private final BaseUserService userQueryService;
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
