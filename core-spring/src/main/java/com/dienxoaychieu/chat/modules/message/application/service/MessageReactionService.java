package com.dienxoaychieu.chat.modules.message.application.service;

import com.dienxoaychieu.chat.modules.message.api.dto.response.MessageReactionEventPayload;
import com.dienxoaychieu.chat.modules.message.api.dto.request.MessageReactionRequest;
import com.dienxoaychieu.chat.modules.message.api.dto.response.MessageReactionSummary;
import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.message.domain.entity.MessageReaction;
import com.dienxoaychieu.chat.modules.message.domain.repository.MessageReactionRepository;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.message.application.helper.MessageMutationValidator;
import com.dienxoaychieu.chat.modules.message.application.helper.MessageReactionHelper;
import com.dienxoaychieu.chat.modules.message.application.helper.MessageRealtimeHelper;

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
