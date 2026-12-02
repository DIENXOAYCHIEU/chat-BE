package com.dienxoaychieu.chat.modules.user.interfaces;

import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.core.entities.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public interface IQueryMessage {
    Message findEntityById(Long messageId);
    boolean existsInRoom(Long messageId, Long roomId);
    Page<MessageResponse> getMessagesByRoom(Long roomId, Pageable pageable);
    Page<MessageResponse> searchMessagesInRoom(Long roomId, String keyword, Pageable pageable);
    long countUnreadMessages(Long roomId, Long lastReadMessageId, Long userId);
    Map<Long, Long> getUnreadCountMapByRoomIds(List<Long> roomIds, Long userId);
    Map<Long, MessageResponse> getMessageResponseMapByIds(Collection<Long> messageIds);
}
