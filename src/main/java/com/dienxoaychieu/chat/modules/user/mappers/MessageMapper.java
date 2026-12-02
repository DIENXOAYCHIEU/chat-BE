package com.dienxoaychieu.chat.modules.user.mappers;

import com.dienxoaychieu.chat.modules.user.dtos.message.MessageCreateRequest;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.User;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MessageMapper {

    private final ModelMapper modelMapper;

    public Message toMessageEntity(MessageCreateRequest request) {
        Message message = new Message();
        message.setType(request.getType());
        message.setContent(request.getContent());
        return message;
    }

    public MessageResponse toMessageResponse(Message message) {
        if (message == null) {
            return null;
        }

        MessageResponse response = modelMapper.map(message, MessageResponse.class);

        if (message.getRoom() != null) {
            response.setRoomId(message.getRoom().getId());
        }

        User sender = message.getSender();
        if (sender != null) {
            String displayName = (sender.getName() != null && !sender.getName().isBlank())
                    ? sender.getName()
                    : sender.getUsername();
            response.setSenderId(sender.getId());
            response.setSenderName(displayName);
            response.setSenderAvatar(sender.getAvatar());
        } else {
            response.setSenderName("Hệ thống");
        }

        Message replyTo = message.getReplyTo();
        if (replyTo != null) {
            response.setReplyToId(replyTo.getId());
            response.setReplyToContent(
                    Boolean.TRUE.equals(replyTo.getIsDeleted())
                            ? "Tin nhắn đã bị thu hồi"
                            : replyTo.getContent()
            );
        }

        if (Boolean.TRUE.equals(message.getIsDeleted())) {
            response.setContent("Tin nhắn đã bị thu hồi");
            response.setFileUrl(null);
        }

        return response;
    }

    public Page<MessageResponse> toMessageResponsePage(Page<Message> messagePage) {
        return messagePage.map(this::toMessageResponse);
    }
}
