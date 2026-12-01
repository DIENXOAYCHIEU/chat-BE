package com.dienxoaychieu.chat.services.admin.moderation;

import com.dienxoaychieu.chat.entities.Message;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.IDelete;
import com.dienxoaychieu.chat.repositories.MessageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AdminDeleteMessageService implements IDelete<Void, Long> {

    private final MessageRepository messageRepository;

    @Override
    @Transactional
    public Void delete(Long messageId) {
        Message message = messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tin nhắn"));
        message.setIsDeleted(true);
        messageRepository.save(message);
        return null;
    }
}