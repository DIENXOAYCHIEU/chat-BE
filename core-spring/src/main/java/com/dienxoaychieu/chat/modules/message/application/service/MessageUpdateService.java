package com.dienxoaychieu.chat.modules.message.application.service;

import com.dienxoaychieu.chat.modules.message.api.mapper.MessageMapper;
import com.dienxoaychieu.chat.modules.message.api.dto.response.MessageResponse;
import com.dienxoaychieu.chat.modules.message.api.dto.request.MessageUpdateRequest;
import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.message.domain.repository.MessageRepository;
import com.dienxoaychieu.chat.modules.moderation.application.service.ContentModerationService;
import com.dienxoaychieu.chat.modules.moderation.application.port.AiModerationPort;
import com.dienxoaychieu.chat.modules.moderation.domain.entity.BannedWord;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.message.application.helper.MessageAccessValidator;
import com.dienxoaychieu.chat.modules.message.application.helper.MessageMentionHelper;
import com.dienxoaychieu.chat.modules.message.application.helper.MessageMutationValidator;
import com.dienxoaychieu.chat.modules.message.application.helper.MessageReactionHelper;
import com.dienxoaychieu.chat.modules.message.application.helper.MessageRealtimeHelper;

// Chỉnh sửa nội dung tin nhắn văn bản và kiểm tra từ khóa cấm
@Service("messageUpdateService")
@RequiredArgsConstructor
public class MessageUpdateService implements UpdateUseCase<MessageResponse, MessageUpdateRequest> {

    private final MessageRepository messageRepository;
    private final BaseMessageService baseMessageService;
    private final UserQueryService baseUserService;
    private final MessageMapper messageMapper;
    private final MessageReactionHelper messageReactionHelper;
    private final MessageRealtimeHelper messageRealtimeHelper;
    private final ContentModerationService contentModerationService;
    private final AiModerationPort aiModerationPort;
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
        aiModerationPort.enqueueForAiModeration(saved);

        MessageResponse response = messageMapper.toMessageResponse(saved);
        messageReactionHelper.enrichReactions(List.of(response), currentUser.getId());
        messageRealtimeHelper.sendUpdatedMessage(room.getId(), response);
        return response;
    }
}
