package com.dienxoaychieu.chat.modules.message.api.mapper;

import com.dienxoaychieu.chat.modules.message.api.dto.request.MessageCreateRequest;
import com.dienxoaychieu.chat.modules.message.api.dto.response.MessageResponse;
import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.constants.AppConstants;
import java.util.Collections;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

// Chuyển đổi thực thể Message và request sang DTO/entity tương ứng
@Component
@RequiredArgsConstructor
public class MessageMapper {

    private final ModelMapper modelMapper;

    // Chuyển đổi MessageCreateRequest sang thực thể Message mới
    public Message toMessageEntity(MessageCreateRequest request) {
        Message message = new Message();
        message.setType(request.getType());
        message.setContent(request.getContent());
        return message;
    }

    // Chuyển đổi thực thể Message sang MessageResponse DTO (ẩn nội dung nếu đã thu hồi)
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
            response.setSenderName(AppConstants.SYSTEM_SENDER_NAME);
        }

        Message replyTo = message.getReplyTo();
        if (replyTo != null) {
            response.setReplyToId(replyTo.getId());
            response.setReplyToContent(
                    replyTo.isDeleted()
                            ? "Tin nhắn đã bị thu hồi"
                            : replyTo.getContent()
            );
        }

        response.setIsEdited(message.isEdited());
        response.setEditedAt(message.getEditedAt());
        response.setIsForwarded(message.isForwarded());
        response.setMentionedUserIds(
                message.getMentionedUserIds() != null
                        ? List.copyOf(message.getMentionedUserIds())
                        : Collections.emptyList()
        );

        if (message.isDeleted()) {
            response.setContent("Tin nhắn đã bị thu hồi");
            response.setFileUrl(null);
            response.setFileName(null);
            response.setFileSize(null);
            response.setMimeType(null);
            response.setReactions(Collections.emptyList());
        }

        return response;
    }

    // Chuyển đổi danh sách phân trang Page<Message> sang Page<MessageResponse>
    public Page<MessageResponse> toMessageResponsePage(Page<Message> messagePage) {
        return messagePage.map(this::toMessageResponse);
    }
}
