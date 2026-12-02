package com.dienxoaychieu.chat.core.services;

import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.core.interfaces.IBaseMessageService;
import com.dienxoaychieu.chat.core.repositories.MessageRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("baseMessageService")
@RequiredArgsConstructor
public class BaseMessageService implements IBaseMessageService {

    private final MessageRepository messageRepository;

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
    @Transactional
    public Message softDelete(Message message) {
        message.setIsDeleted(true);
        return messageRepository.save(message);
    }

    @Override
    @Transactional
    public Message softDeleteById(Long messageId) {
        Message message = findEntityById(messageId);
        return softDelete(message);
    }

    @Override
    public List<Message> findContextMessages(Long roomId, long targetMessageId, int window) {
        long fromId = Math.max(1L, targetMessageId - window);
        long toId = targetMessageId + window;
        return messageRepository.findContextMessages(roomId, fromId, toId);
    }
}
