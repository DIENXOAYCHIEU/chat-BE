package com.dienxoaychieu.chat.modules.message.application.service;

import com.dienxoaychieu.chat.modules.message.api.dto.request.MessageForwardRequest;
import com.dienxoaychieu.chat.modules.message.api.dto.response.MessageResponse;
import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.message.domain.repository.MessageRepository;
import com.dienxoaychieu.chat.modules.moderation.application.service.ContentModerationService;
import com.dienxoaychieu.chat.modules.moderation.domain.entity.BannedWord;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomRepository;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.message.application.helper.MessageAccessValidator;
import com.dienxoaychieu.chat.modules.message.application.helper.MessageDispatchContext;
import com.dienxoaychieu.chat.modules.message.application.helper.MessageDispatchHelper;
import com.dienxoaychieu.chat.modules.message.application.helper.MessageMutationValidator;

// Dịch vụ chuyển tiếp tin nhắn hoặc tệp đính kèm sang các phòng chat đích
@Service("messageForwardService")
@RequiredArgsConstructor
public class MessageForwardService {

    private final MessageRepository messageRepository;
    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final BaseMessageService baseMessageService;
    private final UserQueryService baseUserService;
    private final ContentModerationService contentModerationService;
    private final MessageDispatchHelper messageDispatchHelper;
    private final MessageAccessValidator messageAccessValidator;
    private final MessageMutationValidator messageMutationValidator;

    // Chuyển tiếp tin nhắn hợp lệ sang danh sách phòng đích được chọn (tải theo lô tránh N+1)
    @Transactional
    public List<MessageResponse> forward(Long sourceMessageId, MessageForwardRequest request) {
        User currentUser = baseUserService.getCurrentUser();
        Message sourceMessage = baseMessageService.findEntityById(sourceMessageId);
        messageMutationValidator.validateForwardable(sourceMessage, currentUser.getId());

        List<Long> targetRoomIds = request.getTargetRoomIds().stream()
                .distinct()
                .toList();

        Map<Long, Room> targetRoomMap = loadTargetRooms(targetRoomIds);
        Map<Long, List<RoomDetail>> detailsByRoomId = roomDetailRepository.findAllByRoomIdsWithUser(targetRoomIds)
                .stream()
                .collect(Collectors.groupingBy(detail -> detail.getRoom().getId()));

        List<BannedWord> bannedWords = loadBannedWordsIfHasContent(sourceMessage);
        List<PreparedForward> preparedForwards = prepareForwards(
                sourceMessage, targetRoomIds, targetRoomMap, detailsByRoomId, currentUser, bannedWords
        );

        List<Message> savedMessages = messageRepository.saveAll(
                preparedForwards.stream().map(PreparedForward::message).toList()
        );

        return dispatchAll(preparedForwards, savedMessages, currentUser);
    }

    private Map<Long, Room> loadTargetRooms(List<Long> targetRoomIds) {
        Map<Long, Room> roomMap = roomRepository.findAllById(targetRoomIds).stream()
                .collect(Collectors.toMap(Room::getId, Function.identity()));
        for (Long targetRoomId : targetRoomIds) {
            if (!roomMap.containsKey(targetRoomId)) {
                throw new ResourceNotFoundException("Không tìm thấy phòng chat với ID: " + targetRoomId);
            }
        }
        return roomMap;
    }

    private List<BannedWord> loadBannedWordsIfHasContent(Message sourceMessage) {
        if (sourceMessage.getContent() == null || sourceMessage.getContent().isBlank()) {
            return Collections.emptyList();
        }
        return contentModerationService.loadAllBannedWords();
    }

    private List<PreparedForward> prepareForwards(
            Message source,
            List<Long> targetRoomIds,
            Map<Long, Room> targetRoomMap,
            Map<Long, List<RoomDetail>> detailsByRoomId,
            User currentUser,
            List<BannedWord> bannedWords
    ) {
        List<PreparedForward> prepared = new ArrayList<>(targetRoomIds.size());
        for (Long targetRoomId : targetRoomIds) {
            Room targetRoom = targetRoomMap.get(targetRoomId);
            List<RoomDetail> roomDetails = detailsByRoomId.getOrDefault(targetRoomId, Collections.emptyList());

            messageAccessValidator.validatePreloadedRoomAccess(
                    targetRoom,
                    currentUser,
                    roomDetails,
                    "Bạn đang bị tạm khóa quyền nhắn tin trong phòng ID: " + targetRoomId
            );

            Optional<BannedWord> softBannedWord = contentModerationService.checkBannedWordsSync(
                    source.getContent(), currentUser, targetRoom, bannedWords
            );

            Message forwarded = buildForwardedMessage(source, targetRoom, currentUser);
            prepared.add(new PreparedForward(forwarded, targetRoom, roomDetails, softBannedWord));
        }
        return prepared;
    }

    private List<MessageResponse> dispatchAll(
            List<PreparedForward> preparedForwards,
            List<Message> savedMessages,
            User currentUser
    ) {
        List<MessageResponse> responses = new ArrayList<>(savedMessages.size());
        for (int i = 0; i < savedMessages.size(); i++) {
            PreparedForward item = preparedForwards.get(i);
            Message saved = savedMessages.get(i);
            responses.add(messageDispatchHelper.dispatchSavedMessage(
                    MessageDispatchContext.builder()
                            .savedMessage(saved)
                            .room(item.room())
                            .currentUser(currentUser)
                            .softBannedWord(item.softBannedWord())
                            .roomDetails(item.roomDetails())
                            .validMentions(Collections.emptyList())
                            .previewText(previewContent(saved))
                            .build()
            ));
        }
        return responses;
    }

    private Message buildForwardedMessage(Message source, Room targetRoom, User currentUser) {
        return Message.builder()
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

    private record PreparedForward(
            Message message,
            Room room,
            List<RoomDetail> roomDetails,
            Optional<BannedWord> softBannedWord
    ) {}
}
