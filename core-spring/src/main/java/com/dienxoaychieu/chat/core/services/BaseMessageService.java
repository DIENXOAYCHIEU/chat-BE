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

    // Tìm thực thể tin nhắn theo ID (ném lỗi 404 nếu không tồn tại)
    @Override
    @Transactional(readOnly = true)
    public Message findEntityById(Long messageId) {
        return messageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tin nhắn với ID: " + messageId));
    }

    // Kiểm tra tin nhắn có thuộc về phòng chat chỉ định hay không
    @Override
    @Transactional(readOnly = true)
    public boolean existsInRoom(Long messageId, Long roomId) {
        return messageRepository.existsByIdAndRoomId(messageId, roomId);
    }

    // Đánh dấu thu hồi/xóa mềm đối tượng tin nhắn và lưu xuống DB
    @Override
    @Transactional
    public Message softDelete(Message message) {
        message.setDeleted(true); // Lombok sinh setDeleted() cho kiểu primitive boolean isDeleted
        return messageRepository.save(message);
    }

    // Tìm và đánh dấu thu hồi/xóa mềm tin nhắn theo ID
    @Override
    @Transactional
    public Message softDeleteById(Long messageId) {
        Message message = findEntityById(messageId);
        return softDelete(message);
    }

    // Lấy danh sách tin nhắn ngữ cảnh xung quanh một tin nhắn mục tiêu (trước/sau theo khoảng window)
    @Override
    @Transactional(readOnly = true)
    public List<Message> findContextMessages(Long roomId, long targetMessageId, int window) {
        long fromId = Math.max(1L, targetMessageId - window);
        long toId = targetMessageId + window;
        return messageRepository.findContextMessages(roomId, fromId, toId);
    }
}
