package com.dienxoaychieu.chat.modules.message.application.service;

import com.dienxoaychieu.chat.modules.message.api.mapper.MessageMapper;
import com.dienxoaychieu.chat.modules.message.api.dto.response.MessageResponse;
import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.message.domain.repository.MessageRepository;
import com.dienxoaychieu.chat.modules.message.domain.enums.MessageTypeEnum;
import com.dienxoaychieu.chat.modules.room.application.service.RoomQueryService;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.message.application.helper.MessageReactionHelper;
import com.dienxoaychieu.chat.modules.message.application.helper.MessageSummaryHelper;

// Truy vấn, tìm kiếm tin nhắn, tệp đính kèm và thống kê tin chưa đọc
@Service("messageQueryService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MessageQueryService {

    private static final List<MessageTypeEnum> ALL_ATTACHMENT_TYPES = List.of(
            MessageTypeEnum.IMAGE,
            MessageTypeEnum.VIDEO,
            MessageTypeEnum.AUDIO,
            MessageTypeEnum.FILE
    );

    private final MessageRepository messageRepository;
    private final BaseMessageService baseMessageService;
    private final RoomQueryService baseRoomService;
    private final UserQueryService baseUserService;
    private final MessageMapper messageMapper;
    private final MessageReactionHelper messageReactionHelper;
    private final MessageSummaryHelper messageSummaryHelper;
    public Message findEntityById(Long messageId) {
        return baseMessageService.findEntityById(messageId);
    }
    public boolean existsInRoom(Long messageId, Long roomId) {
        return baseMessageService.existsInRoom(messageId, roomId);
    }

    // Lấy danh sách tin nhắn trong phòng kèm cảm xúc tổng hợp
    public Page<MessageResponse> getMessagesByRoom(Long roomId, Pageable pageable) {
        User currentUser = baseUserService.getCurrentUser();
        baseRoomService.findEntityById(roomId);
        baseRoomService.validateMemberInRoom(roomId, currentUser.getId());

        Page<MessageResponse> responsePage = messageMapper.toMessageResponsePage(
                messageRepository.findByRoomIdWithDetails(roomId, pageable)
        );
        messageReactionHelper.enrichReactions(responsePage.getContent(), currentUser.getId());
        return responsePage;
    }

    // Tìm kiếm tin nhắn văn bản theo từ khóa trong phòng
    public Page<MessageResponse> searchMessagesInRoom(Long roomId, String keyword, Pageable pageable) {
        User currentUser = baseUserService.getCurrentUser();

        if (keyword == null || keyword.trim().isEmpty()) {
            return getMessagesByRoom(roomId, pageable);
        }

        baseRoomService.findEntityById(roomId);
        baseRoomService.validateMemberInRoom(roomId, currentUser.getId());

        Page<MessageResponse> responsePage = messageMapper.toMessageResponsePage(
                messageRepository.searchMessagesInRoom(roomId, keyword.trim(), pageable)
        );
        messageReactionHelper.enrichReactions(responsePage.getContent(), currentUser.getId());
        return responsePage;
    }

    // Lấy kho Media, Tệp đính kèm hoặc Liên kết trong phòng chat theo bộ lọc loại
    public Page<MessageResponse> getRoomAttachments(Long roomId, String type, Pageable pageable) {
        User currentUser = baseUserService.getCurrentUser();
        baseRoomService.findEntityById(roomId);
        baseRoomService.validateMemberInRoom(roomId, currentUser.getId());

        Page<Message> page;
        if (type == null || type.isBlank() || "ALL".equalsIgnoreCase(type.trim())) {
            page = messageRepository.findAttachmentsByRoomAndTypes(roomId, ALL_ATTACHMENT_TYPES, pageable);
        } else if ("LINK".equalsIgnoreCase(type.trim()) || "LINKS".equalsIgnoreCase(type.trim())) {
            page = messageRepository.findLinkMessagesByRoom(roomId, pageable);
        } else if ("MEDIA".equalsIgnoreCase(type.trim())) {
            page = messageRepository.findAttachmentsByRoomAndTypes(
                    roomId, List.of(MessageTypeEnum.IMAGE, MessageTypeEnum.VIDEO), pageable
            );
        } else {
            MessageTypeEnum attachmentType = parseAttachmentType(type);
            page = messageRepository.findAttachmentsByRoomAndTypes(roomId, List.of(attachmentType), pageable);
        }

        Page<MessageResponse> responsePage = messageMapper.toMessageResponsePage(page);
        messageReactionHelper.enrichReactions(responsePage.getContent(), currentUser.getId());
        return responsePage;
    }
    public long countUnreadMessages(Long roomId, Long lastReadMessageId, Long userId) {
        return messageSummaryHelper.countUnreadMessages(roomId, lastReadMessageId, userId);
    }
    public Map<Long, Long> getUnreadCountMapByRoomIds(List<Long> roomIds, Long userId) {
        return messageSummaryHelper.getUnreadCountMapByRoomIds(roomIds, userId);
    }
    public Map<Long, MessageResponse> getMessageResponseMapByIds(Collection<Long> messageIds) {
        return messageSummaryHelper.getMessageResponseMapByIds(messageIds);
    }

    private MessageTypeEnum parseAttachmentType(String rawType) {
        try {
            MessageTypeEnum parsed = MessageTypeEnum.valueOf(rawType.trim().toUpperCase(Locale.ROOT));
            if (!ALL_ATTACHMENT_TYPES.contains(parsed)) {
                throw new BadRequestException("Loại tệp lọc không hợp lệ: " + rawType);
            }
            return parsed;
        } catch (IllegalArgumentException ex) {
            throw new BadRequestException("Loại tệp lọc không hợp lệ (chỉ hỗ trợ IMAGE, VIDEO, AUDIO, FILE, MEDIA, LINK).");
        }
    }
}
