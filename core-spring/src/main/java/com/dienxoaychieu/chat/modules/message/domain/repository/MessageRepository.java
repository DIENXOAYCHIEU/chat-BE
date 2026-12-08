package com.dienxoaychieu.chat.modules.message.domain.repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.dienxoaychieu.chat.modules.message.domain.enums.MessageTypeEnum;
import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    Optional<Message> findByClientMessageId(String clientMessageId);

    boolean existsByIdAndRoomId(Long id, Long roomId);

    @Query(
        value = """
            SELECT m FROM Message m
            LEFT JOIN FETCH m.sender
            LEFT JOIN FETCH m.replyTo
            WHERE m.room.id = :roomId
            ORDER BY m.id DESC
        """,
        countQuery = "SELECT COUNT(m) FROM Message m WHERE m.room.id = :roomId"
    )
    Page<Message> findByRoomIdWithDetails(@Param("roomId") Long roomId, Pageable pageable);

    @Query(
        value = """
            SELECT m FROM Message m
            LEFT JOIN FETCH m.sender
            WHERE m.room.id = :roomId
              AND m.isDeleted = false
              AND m.type <> com.dienxoaychieu.chat.modules.message.domain.enums.MessageTypeEnum.SYSTEM
              AND LOWER(m.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
            ORDER BY m.id DESC
        """,
        countQuery = """
            SELECT COUNT(m) FROM Message m
            WHERE m.room.id = :roomId
              AND m.isDeleted = false
              AND m.type <> com.dienxoaychieu.chat.modules.message.domain.enums.MessageTypeEnum.SYSTEM
              AND LOWER(m.content) LIKE LOWER(CONCAT('%', :keyword, '%'))
        """
    )
    Page<Message> searchMessagesInRoom(
            @Param("roomId") Long roomId,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    // Lọc danh sách tệp đính kèm trong phòng theo loại (IMAGE, VIDEO, AUDIO, FILE)
    @Query(
        value = """
            SELECT m FROM Message m
            LEFT JOIN FETCH m.sender
            WHERE m.room.id = :roomId
              AND m.isDeleted = false
              AND m.type IN :types
              AND m.fileUrl IS NOT NULL
            ORDER BY m.id DESC
        """,
        countQuery = """
            SELECT COUNT(m) FROM Message m
            WHERE m.room.id = :roomId
              AND m.isDeleted = false
              AND m.type IN :types
              AND m.fileUrl IS NOT NULL
        """
    )
    Page<Message> findAttachmentsByRoomAndTypes(
            @Param("roomId") Long roomId,
            @Param("types") Collection<MessageTypeEnum> types,
            Pageable pageable
    );

    // Lọc danh sách tin nhắn chứa liên kết (http/https) trong phòng
    @Query(
        value = """
            SELECT m FROM Message m
            LEFT JOIN FETCH m.sender
            WHERE m.room.id = :roomId
              AND m.isDeleted = false
              AND m.type = com.dienxoaychieu.chat.modules.message.domain.enums.MessageTypeEnum.TEXT
              AND (LOWER(m.content) LIKE '%http://%' OR LOWER(m.content) LIKE '%https://%')
            ORDER BY m.id DESC
        """,
        countQuery = """
            SELECT COUNT(m) FROM Message m
            WHERE m.room.id = :roomId
              AND m.isDeleted = false
              AND m.type = com.dienxoaychieu.chat.modules.message.domain.enums.MessageTypeEnum.TEXT
              AND (LOWER(m.content) LIKE '%http://%' OR LOWER(m.content) LIKE '%https://%')
        """
    )
    Page<Message> findLinkMessagesByRoom(@Param("roomId") Long roomId, Pageable pageable);

    @Query("""
        SELECT COUNT(m) FROM Message m
        WHERE m.room.id = :roomId
          AND m.isDeleted = false
          AND m.id > :lastReadMessageId
          AND (m.sender IS NULL OR m.sender.id <> :userId)
    """)
    long countUnreadMessages(
            @Param("roomId") Long roomId,
            @Param("lastReadMessageId") Long lastReadMessageId,
            @Param("userId") Long userId
    );

    @Query("""
        SELECT COUNT(m) FROM Message m
        WHERE m.room.id = :roomId
          AND m.isDeleted = false
          AND (m.sender IS NULL OR m.sender.id <> :userId)
    """)
    long countAllUnreadMessages(
            @Param("roomId") Long roomId,
            @Param("userId") Long userId
    );

    @Query("""
        SELECT m.room.id, COUNT(m)
        FROM Message m
        JOIN RoomDetail rd ON rd.room.id = m.room.id AND rd.user.id = :userId
        WHERE m.room.id IN :roomIds
          AND m.isDeleted = false
          AND rd.status = com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum.APPROVED
          AND (m.sender IS NULL OR m.sender.id <> :userId)
          AND (rd.lastReadMessageId IS NULL OR m.id > rd.lastReadMessageId)
        GROUP BY m.room.id
    """)
    List<Object[]> countUnreadMessagesByRoomIds(
            @Param("roomIds") List<Long> roomIds,
            @Param("userId") Long userId
    );

    @Query("""
        SELECT m FROM Message m
        LEFT JOIN FETCH m.sender
        LEFT JOIN FETCH m.replyTo
        WHERE m.id IN :messageIds
    """)
    List<Message> findAllByIdsWithDetails(@Param("messageIds") Collection<Long> messageIds);

    @Modifying(flushAutomatically = true)
    @Query("UPDATE Message m SET m.replyTo = null WHERE m.room.id = :roomId")
    void clearReplyToByRoomId(@Param("roomId") Long roomId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Message m WHERE m.room.id = :roomId")
    void deleteAllByRoomId(@Param("roomId") Long roomId);

    long countBySenderId(Long senderId);

    long countByRoomId(Long roomId);

    long countByCreatedAtAfter(LocalDateTime startOfDay);

    // Thống kê số lượng và tổng dung lượng tệp đính kèm theo từng loại tin nhắn
    @Query("""
        SELECT m.type, COUNT(m), COALESCE(SUM(m.fileSize), 0)
        FROM Message m
        WHERE m.isDeleted = false
          AND m.fileUrl IS NOT NULL
        GROUP BY m.type
    """)
    List<Object[]> aggregateStorageStatsByType();

    @Query(
        value = "SELECT DATE(created_at) AS statDate, COUNT(*) AS total FROM messages WHERE created_at BETWEEN :start AND :end GROUP BY DATE(created_at)",
        nativeQuery = true
    )
    List<Object[]> countNewMessagesGroupedByDate(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    @Query("""
        SELECT m FROM Message m
        LEFT JOIN FETCH m.sender
        WHERE m.room.id = :roomId
          AND m.id BETWEEN :fromId AND :toId
        ORDER BY m.id ASC
    """)
    List<Message> findContextMessages(
            @Param("roomId") Long roomId,
            @Param("fromId") Long fromId,
            @Param("toId") Long toId
    );
}
