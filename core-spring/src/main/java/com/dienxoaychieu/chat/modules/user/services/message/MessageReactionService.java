package com.dienxoaychieu.chat.modules.user.services.message;

import com.dienxoaychieu.chat.modules.user.validators.RoomLockValidator;
import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.MessageReaction;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.services.message.BaseMessageService;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.MessageReactionRepository;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageReactionEventPayload;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageReactionRequest;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageReactionSummary;
import com.dienxoaychieu.chat.modules.user.helpers.message.MessageReactionHelper;
import com.dienxoaychieu.chat.modules.user.helpers.message.MessageRealtimeHelper;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Thả hoặc gỡ biểu tượng cảm xúc trên tin nhắn và phát realtime
@Service("messageReactionService")
@RequiredArgsConstructor
public class MessageReactionService {

    private final MessageReactionRepository messageReactionRepository;
    private final BaseMessageService baseMessageService;
    private final BaseRoomService baseRoomService;
    private final BaseUserService baseUserService;
    private final MessageReactionHelper messageReactionHelper;
    private final MessageRealtimeHelper messageRealtimeHelper;
    private final RoomLockValidator roomLockValidator;

    // Thả hoặc gỡ cảm xúc (toggle emoji) trên tin nhắn và phát sự kiện realtime tới phòng chat
    @Transactional
    public MessageReactionEventPayload toggleReaction(Long messageId, MessageReactionRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        Message message = baseMessageService.findEntityById(messageId);
        if (message.isDeleted()) {
            throw new BadRequestException("Không thể thả cảm xúc vào tin nhắn đã bị thu hồi.");
        }

        Room room = message.getRoom();
        roomLockValidator.validate(room);
        baseRoomService.validateMemberInRoom(room.getId(), currentUser.getId());

        String emoji = request.getEmoji().trim();
        Optional<MessageReaction> existing = messageReactionRepository
                .findByMessageIdAndUserIdAndEmoji(messageId, currentUser.getId(), emoji);

        String action;
        if (existing.isPresent()) {
            messageReactionRepository.delete(existing.get());
            messageReactionRepository.flush();
            action = "REMOVED";
        } else {
            MessageReaction reaction = MessageReaction.builder()
                    .message(message)
                    .user(currentUser)
                    .emoji(emoji)
                    .build();
            messageReactionRepository.saveAndFlush(reaction);
            action = "ADDED";
        }

        List<MessageReactionSummary> summaries = messageReactionHelper
                .getMessageReactionSummaries(messageId, currentUser.getId());

        MessageReactionEventPayload eventPayload = MessageReactionEventPayload.builder()
                .messageId(messageId)
                .roomId(room.getId())
                .actorUserId(currentUser.getId())
                .actorUsername(currentUser.getUsername())
                .emoji(emoji)
                .action(action)
                .reactions(summaries)
                .build();

        messageRealtimeHelper.sendReactionUpdated(room.getId(), eventPayload);
        return eventPayload;
    }
}
