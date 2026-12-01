package com.dienxoaychieu.chat.services.user.message;

import com.dienxoaychieu.chat.common.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.entities.Message;
import com.dienxoaychieu.chat.entities.RoomDetail;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.BadRequestException;
import com.dienxoaychieu.chat.interfaces.IDelete;
import com.dienxoaychieu.chat.interfaces.IQueryMessage;
import com.dienxoaychieu.chat.interfaces.IQueryRoom;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.mappers.user.MessageMapper;
import com.dienxoaychieu.chat.repositories.MessageRepository;
import com.dienxoaychieu.chat.services.user.message.helper.MessageRealtimeHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("messageDeleteService")
@RequiredArgsConstructor
public class MessageDeleteService implements IDelete<MessageResponse, Long> {

    private final MessageRepository messageRepository;
    private final IQueryMessage messageQueryService;
    private final IQueryRoom roomQueryService;
    private final IQueryUser userQueryService;
    private final MessageMapper messageMapper;
    private final MessageRealtimeHelper messageRealtimeHelper;

    @Override
    @Transactional
    public MessageResponse delete(Long messageId) {
        User currentUser = userQueryService.getCurrentUser();
        Message message = messageQueryService.findEntityById(messageId);
        RoomDetail memberDetail = roomQueryService.findMemberDetail(message.getRoom().getId(), currentUser.getId());

        if (Boolean.TRUE.equals(message.getIsDeleted())) {
            throw new BadRequestException("Tin nhắn này đã được thu hồi trước đó.");
        }

        boolean isSender = message.getSender() != null && message.getSender().getId().equals(currentUser.getId());
        boolean isRoomAdmin = memberDetail.getRole() == MemberRoleEnum.ADMIN;

        if (!isSender && !isRoomAdmin) {
            throw new BadRequestException("Bạn không có quyền thu hồi tin nhắn này.");
        }

        message.setIsDeleted(true);
        Message deletedMessage = messageRepository.save(message);

        MessageResponse response = messageMapper.toMessageResponse(deletedMessage);
        messageRealtimeHelper.sendDeletedMessage(message.getRoom().getId(), response);
        return response;
    }
}
