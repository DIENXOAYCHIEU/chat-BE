package com.dienxoaychieu.chat.services.user.message;

import com.dienxoaychieu.chat.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.entities.Message;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.IQueryMessage;
import com.dienxoaychieu.chat.interfaces.IQueryRoom;
import com.dienxoaychieu.chat.interfaces.IQueryUser;
import com.dienxoaychieu.chat.mappers.user.MessageMapper;
import com.dienxoaychieu.chat.repositories.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service("messageQueryService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MessageQueryService implements IQueryMessage {

    private final MessageRepository messageRepository;
    private final IQueryRoom roomQueryService;
    private final IQueryUser userQueryService;
    private final MessageMapper messageMapper;

    @Override
    public Message findEntityById(Long messageId) {
        return messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tin nhắn với ID: " + messageId));
    }

    @Override
    public boolean existsInRoom(Long messageId, Long roomId) {
        return messageRepository.existsByIdAndRoomId(messageId, roomId);
    }

    @Override
    public Page<MessageResponse> getMessagesByRoom(Long roomId, Pageable pageable) {
        User currentUser = userQueryService.getCurrentUser();
        roomQueryService.findEntityById(roomId);
        roomQueryService.validateMemberInRoom(roomId, currentUser.getId());

        Page<Message> messagePage = messageRepository.findByRoomIdWithDetails(roomId, pageable);
        return messageMapper.toMessageResponsePage(messagePage);
    }

    @Override
    public Page<MessageResponse> searchMessagesInRoom(Long roomId, String keyword, Pageable pageable) {
        User currentUser = userQueryService.getCurrentUser();

        if (keyword == null || keyword.trim().isEmpty()) {
            return getMessagesByRoom(roomId, pageable);
        }

        roomQueryService.findEntityById(roomId);
        roomQueryService.validateMemberInRoom(roomId, currentUser.getId());

        Page<Message> messagePage = messageRepository.searchMessagesInRoom(
                roomId,
                keyword.trim(),
                pageable
        );
        return messageMapper.toMessageResponsePage(messagePage);
    }

    @Override
    public long countUnreadMessages(Long roomId, Long lastReadMessageId, Long userId) {
        if (lastReadMessageId == null) {
            return messageRepository.countAllUnreadMessages(roomId, userId);
        }
        return messageRepository.countUnreadMessages(roomId, lastReadMessageId, userId);
    }

    @Override
    public Map<Long, Long> getUnreadCountMapByRoomIds(List<Long> roomIds, Long userId) {
        if (roomIds == null || roomIds.isEmpty()) {
            return Collections.emptyMap();
        }

        return messageRepository.countUnreadMessagesByRoomIds(roomIds, userId)
                .stream()
                .collect(Collectors.toMap(
                        row -> ((Number) row[0]).longValue(),
                        row -> ((Number) row[1]).longValue()
                ));
    }

    @Override
    public Map<Long, MessageResponse> getMessageResponseMapByIds(Collection<Long> messageIds) {
        if (messageIds == null || messageIds.isEmpty()) {
            return Collections.emptyMap();
        }

        Set<Long> uniqueIds = messageIds.stream()
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        if (uniqueIds.isEmpty()) {
            return Collections.emptyMap();
        }

        return messageRepository.findAllByIdsWithDetails(uniqueIds)
                .stream()
                .map(messageMapper::toMessageResponse)
                .collect(Collectors.toMap(
                        MessageResponse::getId,
                        Function.identity()
                ));
    }
}
