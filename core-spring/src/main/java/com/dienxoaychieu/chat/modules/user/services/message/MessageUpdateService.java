package com.dienxoaychieu.chat.modules.user.services.message;

import com.dienxoaychieu.chat.core.broker.moderation.RedisModerationProducer;
import com.dienxoaychieu.chat.core.constants.AppConstants;
import com.dienxoaychieu.chat.core.entities.BannedWord;
import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.enums.MessageTypeEnum;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.interfaces.IUpdate;
import com.dienxoaychieu.chat.core.repositories.MessageRepository;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.services.message.BaseMessageService;
import com.dienxoaychieu.chat.core.services.moderation.ContentModerationService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageUpdateRequest;
import com.dienxoaychieu.chat.modules.user.helpers.message.MessageReactionHelper;
import com.dienxoaychieu.chat.modules.user.helpers.message.MessageRealtimeHelper;
import com.dienxoaychieu.chat.modules.user.mappers.MessageMapper;
import com.dienxoaychieu.chat.modules.user.validators.MessageAccessValidator;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Chỉnh sửa nội dung tin nhắn văn bản và kiểm tra từ khóa cấm
@Service("messageUpdateService")
@RequiredArgsConstructor
public class MessageUpdateService implements IUpdate<MessageResponse, MessageUpdateRequest> {

    private final MessageRepository messageRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final BaseMessageService baseMessageService;
    private final BaseUserService baseUserService;
    private final MessageMapper messageMapper;
    private final MessageReactionHelper messageReactionHelper;
    private final MessageRealtimeHelper messageRealtimeHelper;
    private final ContentModerationService contentModerationService;
    private final RedisModerationProducer redisModerationProducer;
    private final MessageAccessValidator messageAccessValidator;

    @Override
    @Transactional
    public MessageResponse update(MessageUpdateRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        Message message = baseMessageService.findEntityById(request.getMessageId());

        validateEditable(message, currentUser);

        Room room = message.getRoom();
        messageAccessValidator.validateRoomAccess(room, currentUser, "Bạn đang bị tạm khóa quyền nhắn tin trong phòng này.");

        String trimmedContent = request.getContent().trim();
        Optional<BannedWord> softBannedWord = contentModerationService.checkBannedWordsSync(trimmedContent, currentUser, room);

        message.setContent(trimmedContent);
        message.setEdited(true);
        message.setEditedAt(LocalDateTime.now());
        if (request.getMentionedUserIds() != null) {
            message.setMentionedUserIds(filterValidMentions(room.getId(), currentUser.getId(), request.getMentionedUserIds()));
        }

        Message saved = messageRepository.save(message);
        softBannedWord.ifPresent(word -> contentModerationService.createPendingKeywordAlert(saved, word));
        redisModerationProducer.enqueueForAiModeration(saved);

        MessageResponse response = messageMapper.toMessageResponse(saved);
        messageReactionHelper.enrichReactions(List.of(response), currentUser.getId());
        messageRealtimeHelper.sendUpdatedMessage(room.getId(), response);
        return response;
    }

    private void validateEditable(Message message, User currentUser) {
        if (message.isDeleted()) {
            throw new BadRequestException("Không thể chỉnh sửa tin nhắn đã bị thu hồi.");
        }
        if (message.getType() != MessageTypeEnum.TEXT) {
            throw new BadRequestException("Chỉ hỗ trợ chỉnh sửa tin nhắn văn bản (TEXT).");
        }
        if (message.getSender() == null || !message.getSender().getId().equals(currentUser.getId())) {
            throw new ForbiddenException("Bạn chỉ có thể chỉnh sửa tin nhắn của chính mình.");
        }
        if (isEditTimeExpired(message.getCreatedAt())) {
            throw new BadRequestException(
                    "Đã quá thời gian " + AppConstants.MESSAGE_EDIT_TIME_LIMIT_MINUTES + " phút để chỉnh sửa tin nhắn."
            );
        }
    }

    private List<Long> filterValidMentions(Long roomId, Long senderId, List<Long> requestedMentions) {
        Set<Long> roomMemberIds = roomDetailRepository.findAllByRoomIdWithUser(roomId).stream()
                .filter(d -> d.getUser() != null && !d.getUser().getId().equals(senderId))
                .map(d -> d.getUser().getId())
                .collect(Collectors.toSet());

        return requestedMentions.stream()
                .filter(roomMemberIds::contains)
                .distinct()
                .toList();
    }

    private boolean isEditTimeExpired(LocalDateTime createdAt) {
        return createdAt != null
                && Duration.between(createdAt, LocalDateTime.now()).toMinutes() >= AppConstants.MESSAGE_EDIT_TIME_LIMIT_MINUTES;
    }
}
