package com.dienxoaychieu.chat.modules.user.services.message;

import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IBaseMessageService;
import com.dienxoaychieu.chat.core.interfaces.IBaseRoomService;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.repositories.MessageRepository;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.modules.user.interfaces.IQueryMessage;
import com.dienxoaychieu.chat.modules.user.mappers.MessageMapper;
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
    private final IBaseMessageService baseMessageService;
    private final IBaseRoomService baseRoomService;
    private final IBaseUserService baseUserService;
    private final MessageMapper messageMapper;

    @Override
    public Message findEntityById(Long messageId) {
        return baseMessageService.findEntityById(messageId);
    }

    @Override
    public boolean existsInRoom(Long messageId, Long roomId) {
        return baseMessageService.existsInRoom(messageId, roomId);
    }

    @Override
    public Page<MessageResponse> getMessagesByRoom(Long roomId, Pageable pageable) {
        User currentUser = baseUserService.getCurrentUser();
        baseRoomService.findEntityById(roomId);
        baseRoomService.validateMemberInRoom(roomId, currentUser.getId());

        Page<Message> messagePage = messageRepository.findByRoomIdWithDetails(roomId, pageable);
        return messageMapper.toMessageResponsePage(messagePage);
    }

    @Override
    public Page<MessageResponse> searchMessagesInRoom(Long roomId, String keyword, Pageable pageable) {
        User currentUser = baseUserService.getCurrentUser();

        if (keyword == null || keyword.trim().isEmpty()) {
            return getMessagesByRoom(roomId, pageable);
        }

        baseRoomService.findEntityById(roomId);
        baseRoomService.validateMemberInRoom(roomId, currentUser.getId());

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
