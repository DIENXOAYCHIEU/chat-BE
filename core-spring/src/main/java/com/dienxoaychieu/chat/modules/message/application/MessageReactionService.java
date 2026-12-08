package com.dienxoaychieu.chat.modules.message.application;

import com.dienxoaychieu.chat.modules.message.api.dto.MessageReactionEventPayload;
import com.dienxoaychieu.chat.modules.message.api.dto.MessageReactionRequest;
import com.dienxoaychieu.chat.modules.message.api.dto.MessageReactionSummary;
import com.dienxoaychieu.chat.modules.message.domain.model.Message;
import com.dienxoaychieu.chat.modules.message.domain.model.MessageReaction;
import com.dienxoaychieu.chat.modules.message.domain.repository.MessageReactionRepository;
import com.dienxoaychieu.chat.modules.room.domain.model.Room;
import com.dienxoaychieu.chat.modules.user.application.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.model.User;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Thả hoặc gỡ biểu tượng cảm xúc trên tin nhắn và phát realtime
@Service("messageReactionService")
@RequiredArgsConstructor
public class MessageReactionService {

    private final MessageReactionRepository messageReactionRepository;
    private final BaseMessageService baseMessageService;
    private final UserQueryService baseUserService;
    private final MessageReactionHelper messageReactionHelper;
    private final MessageRealtimeHelper messageRealtimeHelper;
    private final MessageMutationValidator messageMutationValidator;

    // Thả hoặc gỡ cảm xúc (toggle emoji) trên tin nhắn và phát sự kiện realtime tới phòng chat
    @Transactional
    public MessageReactionEventPayload toggleReaction(Long messageId, MessageReactionRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        Message message = baseMessageService.findEntityById(messageId);
        messageMutationValidator.validateReactable(message, currentUser);

        Room room = message.getRoom();
        String emoji = request.getEmoji().trim();
        Optional<MessageReaction> existing = messageReactionRepository
                .findByMessageIdAndUserIdAndEmoji(messageId, currentUser.getId(), emoji);

        String action = toggleReactionRecord(existing, message, currentUser, emoji);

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

    private String toggleReactionRecord(
            Optional<MessageReaction> existing,
            Message message,
            User currentUser,
            String emoji
    ) {
        if (existing.isPresent()) {
            messageReactionRepository.delete(existing.get());
            messageReactionRepository.flush();
            return "REMOVED";
        }
        MessageReaction reaction = MessageReaction.builder()
                .message(message)
                .user(currentUser)
                .emoji(emoji)
                .build();
        messageReactionRepository.saveAndFlush(reaction);
        return "ADDED";
    }
}
