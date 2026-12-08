package com.dienxoaychieu.chat.modules.room.application.service;

import com.dienxoaychieu.chat.modules.message.api.mapper.MessageMapper;
import com.dienxoaychieu.chat.modules.message.application.service.BaseMessageService;
import com.dienxoaychieu.chat.modules.message.application.helper.MessageRealtimeHelper;
import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.room.api.dto.response.MessageUnpinnedPayload;
import com.dienxoaychieu.chat.modules.room.api.dto.response.PinnedMessageResponse;
import com.dienxoaychieu.chat.modules.room.domain.entity.PinnedMessage;
import com.dienxoaychieu.chat.modules.room.domain.repository.PinnedMessageRepository;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomLockValidator;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomPinValidator;

// Xử lý ghim, bỏ ghim và lấy danh sách tin nhắn đã ghim của phòng chat
@Service
@RequiredArgsConstructor
public class RoomPinService {

    private final PinnedMessageRepository pinnedMessageRepository;
    private final RoomQueryService baseRoomService;
    private final BaseMessageService baseMessageService;
    private final UserQueryService baseUserService;
    private final MessageMapper messageMapper;
    private final MessageRealtimeHelper messageRealtimeHelper;
    private final RoomLockValidator roomLockValidator;
    private final RoomPinValidator roomPinValidator;

    // Ghim một tin nhắn quan trọng lên đầu cuộc trò chuyện (nhóm yêu cầu quyền ADMIN phòng)
    @Transactional
    public PinnedMessageResponse pinMessage(Long roomId, Long messageId) {
        User currentUser = baseUserService.getCurrentUser();
        Room room = baseRoomService.findEntityById(roomId);
        roomLockValidator.validate(room);

        RoomDetail memberDetail = baseRoomService.findMemberDetail(roomId, currentUser.getId());
        roomPinValidator.validatePinPermission(room, memberDetail);

        Message message = baseMessageService.findEntityById(messageId);
        roomPinValidator.validatePinnableMessage(roomId, message);

        PinnedMessage pinned = PinnedMessage.builder()
                .room(room)
                .message(message)
                .pinnedBy(currentUser)
                .build();
        PinnedMessage saved = pinnedMessageRepository.save(pinned);

        PinnedMessageResponse response = toResponse(saved);
        messageRealtimeHelper.sendMessagePinned(roomId, response);
        return response;
    }

    // Bỏ ghim tin nhắn khỏi cuộc trò chuyện và thông báo realtime
    @Transactional
    public void unpinMessage(Long roomId, Long messageId) {
        User currentUser = baseUserService.getCurrentUser();
        Room room = baseRoomService.findEntityById(roomId);
        roomLockValidator.validate(room);

        RoomDetail memberDetail = baseRoomService.findMemberDetail(roomId, currentUser.getId());
        roomPinValidator.validatePinPermission(room, memberDetail);

        PinnedMessage pinned = pinnedMessageRepository.findByRoomIdAndMessageId(roomId, messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Tin nhắn này chưa được ghim trong phòng."));

        pinnedMessageRepository.delete(pinned);
        messageRealtimeHelper.sendMessageUnpinned(roomId, new MessageUnpinnedPayload(roomId, messageId));
    }

    // Lấy danh sách tin nhắn đang được ghim trong phòng chat
    @Transactional(readOnly = true)
    public List<PinnedMessageResponse> getPinnedMessages(Long roomId) {
        User currentUser = baseUserService.getCurrentUser();
        baseRoomService.findEntityById(roomId);
        baseRoomService.validateMemberInRoom(roomId, currentUser.getId());

        return pinnedMessageRepository.findAllByRoomIdWithDetails(roomId).stream()
                .map(this::toResponse)
                .toList();
    }

    private PinnedMessageResponse toResponse(PinnedMessage pinned) {
        User actor = pinned.getPinnedBy();
        return PinnedMessageResponse.builder()
                .id(pinned.getId())
                .roomId(pinned.getRoom().getId())
                .message(messageMapper.toMessageResponse(pinned.getMessage()))
                .pinnedByUserId(actor != null ? actor.getId() : null)
                .pinnedByName(actor != null ? actor.getDisplayName() : null)
                .pinnedAt(pinned.getPinnedAt())
                .build();
    }
}
