package com.dienxoaychieu.chat.modules.user.services.message;

import com.dienxoaychieu.chat.core.entities.BannedWord;
import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.enums.MessageTypeEnum;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.interfaces.ICreate;
import com.dienxoaychieu.chat.core.repositories.MessageRepository;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.services.moderation.ContentModerationService;
import com.dienxoaychieu.chat.core.services.storage.LocalFileStorageService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.validators.MessageFileValidator;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageCreateRequest;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.modules.user.helpers.message.MessageDispatchContext;
import com.dienxoaychieu.chat.modules.user.helpers.message.MessageDispatchHelper;
import com.dienxoaychieu.chat.modules.user.helpers.message.MessageMentionHelper;
import com.dienxoaychieu.chat.modules.user.mappers.MessageMapper;
import com.dienxoaychieu.chat.modules.user.services.room.RoomQueryService;
import com.dienxoaychieu.chat.modules.user.validators.MessageAccessValidator;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

// Dịch vụ tạo và gửi tin nhắn mới (văn bản hoặc đính kèm tệp) vào phòng chat
@Service("messageCreateService")
@RequiredArgsConstructor
public class MessageCreateService implements ICreate<MessageResponse, MessageCreateRequest> {

    private final MessageRepository messageRepository;
    private final RoomQueryService roomQueryService;
    private final BaseUserService userQueryService;
    private final MessageQueryService messageQueryService;
    private final MessageMapper messageMapper;
    private final LocalFileStorageService fileStorage;
    private final RoomDetailRepository roomDetailRepository;
    private final MessageFileValidator messageFileValidator;
    private final ContentModerationService contentModerationService;
    private final MessageDispatchHelper messageDispatchHelper;
    private final MessageAccessValidator messageAccessValidator;
    private final MessageMentionHelper messageMentionHelper;

    // Tạo tin nhắn mới, kiểm tra tệp/từ cấm và điều phối thông báo + realtime
    @Override
    @Transactional
    public MessageResponse create(MessageCreateRequest request) {
        User currentUser = userQueryService.getCurrentUser();
        Room room = roomQueryService.findEntityById(request.getRoomId());
        messageAccessValidator.validateRoomAccess(
                room, currentUser, "Bạn đang bị tạm khóa quyền gửi tin nhắn trong phòng này."
        );

        MultipartFile uploadedFile = request.getFileUrl();
        boolean hasFile = uploadedFile != null && !uploadedFile.isEmpty();
        String trimmedContent = trimAndValidateContent(request.getContent(), hasFile);

        MessageTypeEnum resolvedType = resolveMessageType(request.getType(), hasFile);
        Message replyToMessage = resolveReplyTo(request.getReplyToId(), room.getId());
        Optional<BannedWord> softBannedWord = contentModerationService.checkBannedWordsSync(
                trimmedContent, currentUser, room
        );

        List<RoomDetail> roomDetails = roomDetailRepository.findAllByRoomIdWithUser(room.getId());
        List<Long> validMentions = messageMentionHelper.filterValidMentions(
                request.getMentionedUserIds(), roomDetails, currentUser.getId()
        );

        Message message = buildMessageEntity(
                request, room, currentUser, resolvedType, trimmedContent, replyToMessage, validMentions
        );
        attachFileIfPresent(message, uploadedFile, hasFile, resolvedType);

        Message savedMessage = messageRepository.save(message);
        return messageDispatchHelper.dispatchSavedMessage(
                MessageDispatchContext.builder()
                        .savedMessage(savedMessage)
                        .room(room)
                        .currentUser(currentUser)
                        .softBannedWord(softBannedWord)
                        .roomDetails(roomDetails)
                        .validMentions(validMentions)
                        .previewText(notificationPreview(savedMessage))
                        .build()
        );
    }

    private String trimAndValidateContent(String rawContent, boolean hasFile) {
        String trimmedContent = rawContent != null ? rawContent.trim() : null;
        boolean hasText = trimmedContent != null && !trimmedContent.isEmpty();
        if (!hasText && !hasFile) {
            throw new BadRequestException("Tin nhắn phải có nội dung văn bản hoặc tệp đính kèm.");
        }
        return trimmedContent;
    }

    private Message buildMessageEntity(
            MessageCreateRequest request,
            Room room,
            User currentUser,
            MessageTypeEnum resolvedType,
            String trimmedContent,
            Message replyToMessage,
            List<Long> validMentions
    ) {
        Message message = messageMapper.toMessageEntity(request);
        message.setRoom(room);
        message.setSender(currentUser);
        message.setType(resolvedType);
        message.setContent(trimmedContent);
        message.setReplyTo(replyToMessage);
        message.setMentionedUserIds(validMentions);
        return message;
    }

    private void attachFileIfPresent(
            Message message,
            MultipartFile uploadedFile,
            boolean hasFile,
            MessageTypeEnum resolvedType
    ) {
        if (!hasFile) {
            return;
        }
        String detectedMime = messageFileValidator.validateAndDetectMime(uploadedFile, resolvedType);
        message.setFileUrl(fileStorage.uploadFile(uploadedFile, "messages"));
        message.setFileName(uploadedFile.getOriginalFilename());
        message.setFileSize(uploadedFile.getSize());
        message.setMimeType(detectedMime);
    }

    private MessageTypeEnum resolveMessageType(MessageTypeEnum requestedType, boolean hasFile) {
        if (hasFile && (requestedType == null || requestedType == MessageTypeEnum.TEXT)) {
            return MessageTypeEnum.FILE;
        }
        return requestedType != null ? requestedType : MessageTypeEnum.TEXT;
    }

    private Message resolveReplyTo(Long replyToId, Long roomId) {
        if (replyToId == null) {
            return null;
        }
        Message replyTo = messageQueryService.findEntityById(replyToId);
        if (!replyTo.getRoom().getId().equals(roomId)) {
            throw new BadRequestException("Không thể trả lời tin nhắn từ phòng chat khác.");
        }
        return replyTo;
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
