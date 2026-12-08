package com.dienxoaychieu.chat.modules.message.application.service;

import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.message.domain.repository.MessageRepository;
import com.dienxoaychieu.chat.modules.room.domain.repository.PinnedMessageRepository;
import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Dịch vụ lõi thao tác thực thể tin nhắn dùng chung giữa các module
@Service("baseMessageService")
@RequiredArgsConstructor
public class BaseMessageService {

    private final MessageRepository messageRepository;
    private final PinnedMessageRepository pinnedMessageRepository;

    // Tìm thực thể tin nhắn theo ID (ném lỗi 404 nếu không tồn tại)
    @Transactional(readOnly = true)
    public Message findEntityById(Long messageId) {
        return messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tin nhắn với ID: " + messageId));
    }

    // Kiểm tra tin nhắn có thuộc về phòng chat chỉ định hay không
    @Transactional(readOnly = true)
    public boolean existsInRoom(Long messageId, Long roomId) {
        return messageRepository.existsByIdAndRoomId(messageId, roomId);
    }

    // Đánh dấu thu hồi/xóa mềm đối tượng tin nhắn và gỡ ghim liên quan
    @Transactional
    public Message softDelete(Message message) {
        message.setDeleted(true); // Lombok sinh setDeleted() cho kiểu primitive boolean isDeleted
        pinnedMessageRepository.deleteAllByMessageId(message.getId());
        return messageRepository.save(message);
    }

    // Tìm và đánh dấu thu hồi/xóa mềm tin nhắn theo ID
    @Transactional
    public Message softDeleteById(Long messageId) {
        Message message = findEntityById(messageId);
        return softDelete(message);
    }

    // Lấy danh sách tin nhắn ngữ cảnh xung quanh một tin nhắn mục tiêu (trước/sau theo khoảng window)
    @Transactional(readOnly = true)
    public List<Message> findContextMessages(Long roomId, long targetMessageId, int window) {
        long fromId = Math.max(1L, targetMessageId - window);
        long toId = targetMessageId + window;
        return messageRepository.findContextMessages(roomId, fromId, toId);
    }
}
