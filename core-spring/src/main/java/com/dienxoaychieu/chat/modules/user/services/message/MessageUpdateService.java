package com.dienxoaychieu.chat.modules.user.services.message;

import com.dienxoaychieu.chat.core.broker.moderation.RedisModerationProducer;
import com.dienxoaychieu.chat.core.entities.BannedWord;
import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.repositories.MessageRepository;
import com.dienxoaychieu.chat.core.services.message.BaseMessageService;
import com.dienxoaychieu.chat.core.services.moderation.ContentModerationService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageUpdateRequest;
import com.dienxoaychieu.chat.modules.user.helpers.message.MessageMentionHelper;
import com.dienxoaychieu.chat.modules.user.helpers.message.MessageReactionHelper;
import com.dienxoaychieu.chat.modules.user.helpers.message.MessageRealtimeHelper;
import com.dienxoaychieu.chat.modules.user.mappers.MessageMapper;
import com.dienxoaychieu.chat.modules.user.validators.MessageAccessValidator;
import com.dienxoaychieu.chat.modules.user.validators.MessageMutationValidator;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Chỉnh sửa nội dung tin nhắn văn bản và kiểm tra từ khóa cấm
@Service("messageUpdateService")
@RequiredArgsConstructor
public class MessageUpdateService implements IUpdate<MessageResponse, MessageUpdateRequest> {

    private final MessageRepository messageRepository;
    private final BaseMessageService baseMessageService;
    private final BaseUserService baseUserService;
    private final MessageMapper messageMapper;
    private final MessageReactionHelper messageReactionHelper;
    private final MessageRealtimeHelper messageRealtimeHelper;
    private final ContentModerationService contentModerationService;
    private final RedisModerationProducer redisModerationProducer;
    private final MessageAccessValidator messageAccessValidator;
    private final MessageMutationValidator messageMutationValidator;
    private final MessageMentionHelper messageMentionHelper;

    @Override
    @Transactional
    public MessageResponse update(MessageUpdateRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        Message message = baseMessageService.findEntityById(request.getMessageId());

        messageMutationValidator.validateEditable(message, currentUser);

        Room room = message.getRoom();
        messageAccessValidator.validateRoomAccess(room, currentUser, "Bạn đang bị tạm khóa quyền nhắn tin trong phòng này.");

        String trimmedContent = request.getContent().trim();
        Optional<BannedWord> softBannedWord = contentModerationService.checkBannedWordsSync(trimmedContent, currentUser, room);

        message.setContent(trimmedContent);
        message.setEdited(true);
        message.setEditedAt(LocalDateTime.now());
        if (request.getMentionedUserIds() != null) {
            message.setMentionedUserIds(
                    messageMentionHelper.filterValidMentions(room.getId(), currentUser.getId(), request.getMentionedUserIds())
            );
        }

        Message saved = messageRepository.save(message);
        softBannedWord.ifPresent(word -> contentModerationService.createPendingKeywordAlert(saved, word));
        redisModerationProducer.enqueueForAiModeration(saved);

        MessageResponse response = messageMapper.toMessageResponse(saved);
        messageReactionHelper.enrichReactions(List.of(response), currentUser.getId());
        messageRealtimeHelper.sendUpdatedMessage(room.getId(), response);
        return response;
    }
}
