package com.dienxoaychieu.chat.modules.room.domain.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.dienxoaychieu.chat.modules.room.domain.entity.PinnedMessage;

@Repository
public interface PinnedMessageRepository extends JpaRepository<PinnedMessage, Long> {

    // Kiểm tra tin nhắn đã được ghim trong phòng hay chưa
    boolean existsByRoomIdAndMessageId(Long roomId, Long messageId);

    // Tìm bản ghi tin nhắn ghim theo phòng và tin nhắn
    Optional<PinnedMessage> findByRoomIdAndMessageId(Long roomId, Long messageId);

    // Lấy danh sách tin nhắn được ghim trong phòng kèm thông tin người gửi và người ghim
    @Query("""
        SELECT p FROM PinnedMessage p
        JOIN FETCH p.message m
        LEFT JOIN FETCH m.sender
        LEFT JOIN FETCH m.replyTo
        JOIN FETCH p.pinnedBy
        WHERE p.room.id = :roomId
          AND m.isDeleted = false
        ORDER BY p.pinnedAt DESC
    """)
    List<PinnedMessage> findAllByRoomIdWithDetails(@Param("roomId") Long roomId);

    // Xóa toàn bộ tin nhắn đã ghim khi giải tán phòng
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM PinnedMessage p WHERE p.room.id = :roomId")
    void deleteAllByRoomId(@Param("roomId") Long roomId);

    // Xóa bản ghi ghim khi tin nhắn bị thu hồi/xóa mềm
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM PinnedMessage p WHERE p.message.id = :messageId")
    void deleteAllByMessageId(@Param("messageId") Long messageId);
}
