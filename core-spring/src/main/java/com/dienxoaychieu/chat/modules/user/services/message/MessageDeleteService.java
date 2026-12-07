package com.dienxoaychieu.chat.modules.user.services.message;

import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IDelete;
import com.dienxoaychieu.chat.core.services.message.BaseMessageService;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.modules.user.helpers.message.MessageRealtimeHelper;
import com.dienxoaychieu.chat.modules.user.mappers.MessageMapper;
import com.dienxoaychieu.chat.modules.user.validators.MessageMutationValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Thu hồi (xóa mềm) tin nhắn và đồng bộ realtime tới phòng chat
@Service("messageDeleteService")
@RequiredArgsConstructor
public class MessageDeleteService implements IDelete<MessageResponse, Long> {

    private static final long RECALL_TIME_LIMIT_MINUTES = 15; // Giới hạn 15 phút

    private final BaseMessageService baseMessageService;
    private final BaseRoomService baseRoomService;
    private final BaseUserService baseUserService;
    private final MessageMapper messageMapper;
    private final MessageRealtimeHelper messageRealtimeHelper;
    private final MessageMutationValidator messageMutationValidator;

    @Override
    @Transactional
    public MessageResponse delete(Long messageId) {
        User currentUser = baseUserService.getCurrentUser();
        Message message = baseMessageService.findEntityById(messageId);
        RoomDetail memberDetail = baseRoomService.findMemberDetail(message.getRoom().getId(), currentUser.getId());

        messageMutationValidator.validateDeletable(message, currentUser, memberDetail, RECALL_TIME_LIMIT_MINUTES);

        Message deletedMessage = baseMessageService.softDelete(message);
        MessageResponse response = messageMapper.toMessageResponse(deletedMessage);

        messageRealtimeHelper.sendDeletedMessage(message.getRoom().getId(), response);
        return response;
    }
}
