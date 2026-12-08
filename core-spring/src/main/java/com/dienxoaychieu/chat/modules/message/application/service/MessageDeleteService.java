package com.dienxoaychieu.chat.modules.message.application.service;

import com.dienxoaychieu.chat.modules.message.api.mapper.MessageMapper;
import com.dienxoaychieu.chat.modules.message.api.dto.response.MessageResponse;
import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.room.application.service.RoomQueryService;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.usecase.DeleteUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.message.application.helper.MessageMutationValidator;
import com.dienxoaychieu.chat.modules.message.application.helper.MessageRealtimeHelper;

// Thu hồi (xóa mềm) tin nhắn và đồng bộ realtime tới phòng chat
@Service("messageDeleteService")
@RequiredArgsConstructor
public class MessageDeleteService implements DeleteUseCase<MessageResponse, Long> {

    private static final long RECALL_TIME_LIMIT_MINUTES = 15; // Giới hạn 15 phút

    private final BaseMessageService baseMessageService;
    private final RoomQueryService baseRoomService;
    private final UserQueryService baseUserService;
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
