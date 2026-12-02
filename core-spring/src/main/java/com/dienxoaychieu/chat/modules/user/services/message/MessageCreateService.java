package com.dienxoaychieu.chat.modules.user.services.message;

import com.dienxoaychieu.chat.common.enums.MessageTypeEnum;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageCreateRequest;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomUpdateLastMsgDtRequest;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomUpdateLastMsgRequest;
import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.common.interfaces.ICreate;
import com.dienxoaychieu.chat.core.interfaces.IFileStorage;
import com.dienxoaychieu.chat.modules.user.interfaces.IQueryMessage;
import com.dienxoaychieu.chat.modules.user.interfaces.IQueryRoom;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.common.interfaces.IUpdate;
import com.dienxoaychieu.chat.modules.user.mappers.MessageMapper;
import com.dienxoaychieu.chat.core.repositories.MessageRepository;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.user.services.message.helper.MessageRealtimeHelper;
import com.dienxoaychieu.chat.modules.user.services.notification.helper.NotificationMessageHelper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("messageCreateService")
@RequiredArgsConstructor
public class MessageCreateService implements ICreate<MessageResponse, MessageCreateRequest> {

    private final MessageRepository messageRepository;
    private final IQueryRoom roomQueryService;
    private final IBaseUserService userQueryService;
    private final IQueryMessage messageQueryService;
    private final MessageMapper messageMapper;
    private final IFileStorage fileStorage;
    private final RoomDetailRepository roomDetailRepository;
    private final NotificationMessageHelper notificationMessageHelper;
    private final MessageRealtimeHelper messageRealtimeHelper;

    private final IUpdate<RoomResponse, RoomUpdateLastMsgRequest> roomUpdateLastMsgService;
    private final IUpdate<RoomMemberResponse, RoomUpdateLastMsgDtRequest> roomUpdateLastMsgDtService;

    @Override
    @Transactional
    public MessageResponse create(MessageCreateRequest request) {
        User currentUser = userQueryService.getCurrentUser();
        Room room = roomQueryService.findEntityById(request.getRoomId());
        RoomDetail memberDetail = roomQueryService.findMemberDetail(room.getId(), currentUser.getId());

        if (memberDetail.isChatLocked()) {
            throw new BadRequestException("Bạn đang bị tạm khóa quyền gửi tin nhắn trong phòng này.");
        }

        if ((request.getContent() == null || request.getContent().trim().isEmpty())
                && (request.getFileUrl() == null || request.getFileUrl().isEmpty())) {
            throw new BadRequestException("Tin nhắn phải có nội dung văn bản hoặc tệp đính kèm.");
        }

        Message replyToMessage = null;
        if (request.getReplyToId() != null) {
            replyToMessage = messageQueryService.findEntityById(request.getReplyToId());
            if (!replyToMessage.getRoom().getId().equals(room.getId())) {
                throw new BadRequestException("Không thể trả lời tin nhắn từ phòng chat khác.");
            }
        }

        Message message = messageMapper.toMessageEntity(request);
        message.setRoom(room);
        message.setSender(currentUser);
        message.setType(request.getType() != null ? request.getType() : MessageTypeEnum.TEXT);
        message.setContent(request.getContent() != null ? request.getContent().trim() : null);
        if (request.getFileUrl() != null && !request.getFileUrl().isEmpty()) {
            message.setFileUrl(fileStorage.uploadFile(request.getFileUrl(), "messages"));
        }
        message.setReplyTo(replyToMessage);

        Message savedMessage = messageRepository.save(message);

        roomUpdateLastMsgService.update(RoomUpdateLastMsgRequest.builder()
                .roomId(room.getId())
                .lastMessageId(savedMessage.getId())
                .build());

        roomUpdateLastMsgDtService.update(RoomUpdateLastMsgDtRequest.builder()
                .roomId(room.getId())
                .userId(currentUser.getId())
                .lastReadMessageId(savedMessage.getId())
                .build());

        List<User> roomMembers = roomDetailRepository.findAllByRoomIdWithUser(room.getId()).stream()
                .map(RoomDetail::getUser)
                .toList();
        notificationMessageHelper.notifyNewMessage(
                currentUser,
                room.getId(),
                room.getName(),
                notificationPreview(savedMessage),
                roomMembers
        );

        MessageResponse response = messageMapper.toMessageResponse(savedMessage);
        messageRealtimeHelper.sendNewMessage(room.getId(), response);
        return response;
    }

    private String notificationPreview(Message message) {
        if (message.getContent() != null && !message.getContent().isBlank()) {
            return message.getContent();
        }

        return switch (message.getType()) {
            case IMAGE -> "Đã gửi hình ảnh";
            case VIDEO -> "Đã gửi video";
            case AUDIO -> "Đã gửi âm thanh";
            case SYSTEM -> "Thông báo hệ thống";
            case TEXT, FILE -> "Đã gửi tệp đính kèm";
        };
    }
}
