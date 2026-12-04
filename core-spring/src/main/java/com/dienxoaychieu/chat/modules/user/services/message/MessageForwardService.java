package com.dienxoaychieu.chat.modules.user.services.message;

import com.dienxoaychieu.chat.core.entities.BannedWord;
import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.enums.MessageTypeEnum;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.repositories.MessageRepository;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.services.message.BaseMessageService;
import com.dienxoaychieu.chat.core.services.moderation.ContentModerationService;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageForwardRequest;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.modules.user.helpers.message.MessageDispatchHelper;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Dịch vụ chuyển tiếp tin nhắn hoặc tệp đính kèm sang các phòng chat đích
@Service("messageForwardService")
@RequiredArgsConstructor
public class MessageForwardService {

    private final MessageRepository messageRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final BaseMessageService baseMessageService;
    private final BaseRoomService baseRoomService;
    private final BaseUserService baseUserService;
    private final ContentModerationService contentModerationService;
    private final MessageDispatchHelper messageDispatchHelper;

    // Chuyển tiếp tin nhắn hợp lệ sang danh sách phòng đích được chọn
    @Transactional
    public List<MessageResponse> forward(Long sourceMessageId, MessageForwardRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        Message sourceMessage = baseMessageService.findEntityById(sourceMessageId);

        if (sourceMessage.isDeleted()) {
            throw new BadRequestException("Không thể chuyển tiếp tin nhắn đã bị thu hồi.");
        }
        if (sourceMessage.getType() == MessageTypeEnum.SYSTEM) {
            throw new BadRequestException("Không thể chuyển tiếp tin nhắn hệ thống.");
        }

        baseRoomService.validateMemberInRoom(sourceMessage.getRoom().getId(), currentUser.getId());

        List<Long> targetRoomIds = request.getTargetRoomIds().stream()
                .distinct()
                .toList();

        List<MessageResponse> forwardedResponses = new ArrayList<>(targetRoomIds.size());
        for (Long targetRoomId : targetRoomIds) {
            forwardedResponses.add(forwardToSingleRoom(sourceMessage, targetRoomId, currentUser));
        }
        return forwardedResponses;
    }

    private MessageResponse forwardToSingleRoom(Message source, Long targetRoomId, User currentUser) {
        Room targetRoom = baseRoomService.findEntityById(targetRoomId);
        messageDispatchHelper.validateRoomAccess(
                targetRoom, currentUser, "Bạn đang bị tạm khóa quyền nhắn tin trong phòng ID: " + targetRoomId
        );

        Optional<BannedWord> softBannedWord = contentModerationService.checkBannedWordsSync(
                source.getContent(), currentUser, targetRoom
        );

        Message forwarded = Message.builder()
                .room(targetRoom)
                .sender(currentUser)
                .type(source.getType())
                .content(source.getContent())
                .fileUrl(source.getFileUrl())
                .fileName(source.getFileName())
                .fileSize(source.getFileSize())
                .mimeType(source.getMimeType())
                .isForwarded(true)
                .build();

        Message saved = messageRepository.save(forwarded);
        List<RoomDetail> roomDetails = roomDetailRepository.findAllByRoomIdWithUser(targetRoom.getId());
        return messageDispatchHelper.dispatchSavedMessage(
                saved,
                targetRoom,
                currentUser,
                softBannedWord,
                roomDetails,
                Collections.emptyList(),
                previewContent(saved)
        );
    }

    private String previewContent(Message message) {
        if (message.getContent() != null && !message.getContent().isBlank()) {
            return message.getContent();
        }
        return switch (message.getType()) {
            case IMAGE -> "Đã chuyển tiếp một hình ảnh";
            case VIDEO -> "Đã chuyển tiếp một video";
            case AUDIO -> "Đã chuyển tiếp một âm thanh";
            default -> "Đã chuyển tiếp một tệp đính kèm";
        };
    }
}
