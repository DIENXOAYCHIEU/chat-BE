package com.dienxoaychieu.chat.modules.message.application.helper;

import com.dienxoaychieu.chat.modules.message.api.mapper.MessageMapper;
import com.dienxoaychieu.chat.modules.message.api.dto.response.MessageResponse;
import com.dienxoaychieu.chat.modules.message.domain.repository.MessageRepository;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

// Hỗ trợ tổng hợp số tin nhắn chưa đọc và ánh xạ tin nhắn hàng loạt cho Room/Message
@Component
@RequiredArgsConstructor
public class MessageSummaryHelper {

    private final MessageRepository messageRepository;
    private final MessageMapper messageMapper;

    public long countUnreadMessages(Long roomId, Long lastReadMessageId, Long userId) {
        if (lastReadMessageId == null) {
            return messageRepository.countAllUnreadMessages(roomId, userId);
        }
        return messageRepository.countUnreadMessages(roomId, lastReadMessageId, userId);
    }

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
