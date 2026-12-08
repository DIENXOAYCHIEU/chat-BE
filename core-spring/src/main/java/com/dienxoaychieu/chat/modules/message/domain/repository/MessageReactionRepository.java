package com.dienxoaychieu.chat.modules.message.domain.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.dienxoaychieu.chat.modules.message.domain.entity.MessageReaction;

@Repository
public interface MessageReactionRepository extends JpaRepository<MessageReaction, Long> {

    // Tìm cảm xúc của một user trên tin nhắn với emoji cụ thể
    Optional<MessageReaction> findByMessageIdAndUserIdAndEmoji(Long messageId, Long userId, String emoji);

    // Lấy danh sách tất cả cảm xúc của một tập hợp tin nhắn kèm thông tin người thả
    @Query("""
        SELECT r FROM MessageReaction r
        JOIN FETCH r.user
        WHERE r.message.id IN :messageIds
        ORDER BY r.createdAt ASC
    """)
    List<MessageReaction> findAllByMessageIdInWithUser(@Param("messageIds") Collection<Long> messageIds);

    // Xóa toàn bộ cảm xúc thuộc các tin nhắn trong một phòng (phục vụ giải tán nhóm)
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM MessageReaction r WHERE r.message.room.id = :roomId")
    void deleteAllByRoomId(@Param("roomId") Long roomId);
}
