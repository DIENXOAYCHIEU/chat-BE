package com.dienxoaychieu.chat.modules.user.services.room.pin;

import com.dienxoaychieu.chat.modules.user.validators.RoomLockValidator;
import com.dienxoaychieu.chat.core.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.core.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.PinnedMessage;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.DuplicateResourceException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.core.services.message.BaseMessageService;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.PinnedMessageRepository;
import com.dienxoaychieu.chat.modules.user.dtos.room.pin.PinnedMessageResponse;
import com.dienxoaychieu.chat.modules.user.mappers.MessageMapper;
import com.dienxoaychieu.chat.modules.user.helpers.message.MessageRealtimeHelper;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Xử lý ghim, bỏ ghim và lấy danh sách tin nhắn đã ghim của phòng chat
@Service
@RequiredArgsConstructor
public class RoomPinService {

    private final PinnedMessageRepository pinnedMessageRepository;
    private final BaseRoomService baseRoomService;
    private final BaseMessageService baseMessageService;
    private final BaseUserService baseUserService;
    private final MessageMapper messageMapper;
    private final MessageRealtimeHelper messageRealtimeHelper;
    private final RoomLockValidator roomLockValidator;

    // Ghim một tin nhắn quan trọng lên đầu cuộc trò chuyện (nhóm yêu cầu quyền ADMIN phòng)
    @Transactional
    public PinnedMessageResponse pinMessage(Long roomId, Long messageId) {
        User currentUser = baseUserService.getCurrentUser();
        Room room = baseRoomService.findEntityById(roomId);
        roomLockValidator.validate(room);

        RoomDetail memberDetail = baseRoomService.findMemberDetail(roomId, currentUser.getId());
        validatePinPermission(room, memberDetail);

        Message message = baseMessageService.findEntityById(messageId);
        if (!message.getRoom().getId().equals(roomId)) {
            throw new BadRequestException("Tin nhắn không thuộc về phòng chat này.");
        }
        if (message.isDeleted()) {
            throw new BadRequestException("Không thể ghim tin nhắn đã bị thu hồi.");
        }
        if (pinnedMessageRepository.existsByRoomIdAndMessageId(roomId, messageId)) {
            throw new DuplicateResourceException("Tin nhắn này đã được ghim trước đó.");
        }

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
        validatePinPermission(room, memberDetail);

        PinnedMessage pinned = pinnedMessageRepository.findByRoomIdAndMessageId(roomId, messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Tin nhắn này chưa được ghim trong phòng."));

        pinnedMessageRepository.delete(pinned);
        messageRealtimeHelper.sendMessageUnpinned(roomId, Map.of("roomId", roomId, "messageId", messageId));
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

    private void validatePinPermission(Room room, RoomDetail memberDetail) {
        if (room.getType() == RoomTypeEnum.GROUP && memberDetail.getRole() != MemberRoleEnum.ADMIN) {
            throw new ForbiddenException("Chỉ quản trị viên phòng (ADMIN) mới có quyền ghim hoặc bỏ ghim tin nhắn.");
        }
    }

    private PinnedMessageResponse toResponse(PinnedMessage pinned) {
        User actor = pinned.getPinnedBy();
        String pinnedByName = actor != null
                ? (actor.getName() != null && !actor.getName().isBlank() ? actor.getName() : actor.getUsername())
                : null;
        return PinnedMessageResponse.builder()
                .id(pinned.getId())
                .roomId(pinned.getRoom().getId())
                .message(messageMapper.toMessageResponse(pinned.getMessage()))
                .pinnedByUserId(actor != null ? actor.getId() : null)
                .pinnedByName(pinnedByName)
                .pinnedAt(pinned.getPinnedAt())
                .build();
    }
}
