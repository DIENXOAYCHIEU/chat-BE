package com.dienxoaychieu.chat.modules.user.helpers.message;

import com.dienxoaychieu.chat.core.broker.moderation.RedisModerationProducer;
import com.dienxoaychieu.chat.core.entities.BannedWord;
import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.services.moderation.ContentModerationService;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.modules.user.mappers.MessageMapper;
import com.dienxoaychieu.chat.modules.user.validators.PrivateRoomBlockValidator;
import com.dienxoaychieu.chat.modules.user.helpers.notification.NotificationMessageHelper;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomUpdateLastMsgRequest;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomUpdateLastMsgDtRequest;
import com.dienxoaychieu.chat.modules.user.validators.RoomLockValidator;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Hỗ trợ kiểm tra quyền gửi tin vào phòng và điều phối xử lý hậu kỳ sau khi lưu tin nhắn
@Component
@RequiredArgsConstructor
public class MessageDispatchHelper {

    private final BaseRoomService baseRoomService;
    private final RoomLockValidator roomLockValidator;
    private final PrivateRoomBlockValidator privateRoomBlockValidator;
    private final ContentModerationService contentModerationService;
    private final RedisModerationProducer redisModerationProducer;
    private final NotificationMessageHelper notificationMessageHelper;
    private final MessageMapper messageMapper;
    private final MessageRealtimeHelper messageRealtimeHelper;

    private final IUpdate<RoomResponse, RoomUpdateLastMsgRequest> roomUpdateLastMsgService;
    private final IUpdate<RoomMemberResponse, RoomUpdateLastMsgDtRequest> roomUpdateLastMsgDtService;

    // Kiểm tra phòng không bị khóa, user là thành viên không bị khóa chat và không chặn nhau 1-1
    public void validateRoomAccess(Room room, User currentUser, String chatLockedMessage) {
        roomLockValidator.validate(room);
        RoomDetail memberDetail = baseRoomService.findMemberDetail(room.getId(), currentUser.getId());
        if (memberDetail.isChatLocked()) {
            throw new BadRequestException(chatLockedMessage);
        }
        privateRoomBlockValidator.validateNotBlocked(room, currentUser.getId());
    }

    // Xử lý kiểm duyệt, cập nhật tin nhắn cuối phòng, thông báo và phát sự kiện realtime
    public MessageResponse dispatchSavedMessage(
            Message savedMessage,
            Room room,
            User currentUser,
            Optional<BannedWord> softBannedWord,
            List<RoomDetail> roomDetails,
            List<Long> validMentions,
            String previewText
    ) {
        softBannedWord.ifPresent(word -> contentModerationService.createPendingKeywordAlert(savedMessage, word));
        redisModerationProducer.enqueueForAiModeration(savedMessage);

        roomUpdateLastMsgService.update(RoomUpdateLastMsgRequest.builder()
                .roomId(room.getId())
                .lastMessageId(savedMessage.getId())
                .build());

        roomUpdateLastMsgDtService.update(RoomUpdateLastMsgDtRequest.builder()
                .roomId(room.getId())
                .userId(currentUser.getId())
                .lastReadMessageId(savedMessage.getId())
                .build());

        notificationMessageHelper.notifyNewMessage(
                currentUser,
                room.getId(),
                room.getName(),
                previewText,
                roomDetails,
                validMentions
        );

        MessageResponse response = messageMapper.toMessageResponse(savedMessage);
        messageRealtimeHelper.sendNewMessage(room.getId(), response);
        return response;
    }
}
