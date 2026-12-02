package com.dienxoaychieu.chat.core.repositories;

import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.core.entities.Room;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    @Query("""
        SELECT r FROM Room r
        JOIN r.roomDetails rd1
        JOIN r.roomDetails rd2
        WHERE r.type = :type
          AND rd1.user.id = :userId1
          AND rd2.user.id = :userId2
    """)
    Optional<Room> findPrivateRoomBetweenUsers(
            @Param("userId1") Long userId1,
            @Param("userId2") Long userId2,
            @Param("type") RoomTypeEnum type
    );

    @Query("""
        SELECT r FROM Room r
        JOIN r.roomDetails rd
        WHERE rd.user.id = :userId
        ORDER BY r.updatedAt DESC
    """)
    Page<Room> findRoomsByUserId(@Param("userId") Long userId, Pageable pageable);

    @Query("""
        SELECT r 
        FROM Room r 
        JOIN r.roomDetails rd 
        WHERE rd.user.id = :userId 
          AND r.type = :type 
        ORDER BY r.updatedAt DESC
        """)
    Page<Room> findRoomsByUserId(
        @Param("userId") Long userId, 
        @Param("type") RoomTypeEnum type, 
        Pageable pageable
    );

    @Query(
        value = """
            SELECT DISTINCT r FROM Room r
            JOIN r.roomDetails rd
            JOIN r.roomDetails rdSearch
            WHERE rd.user.id = :userId
              AND (
                  LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(rdSearch.user.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
              )
            ORDER BY r.updatedAt DESC
        """,
        countQuery = """
            SELECT COUNT(DISTINCT r.id) FROM Room r
            JOIN r.roomDetails rd
            JOIN r.roomDetails rdSearch
            WHERE rd.user.id = :userId
              AND (
                  LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(rdSearch.user.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
              )
        """
    )
    Page<Room> searchUserRoomsByName(
            @Param("userId") Long userId,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    @Modifying(clearAutomatically = true)
    @Query("""
        UPDATE Room r 
        SET r.lastMessageId = :messageId, r.updatedAt = CURRENT_TIMESTAMP 
        WHERE r.id = :roomId 
          AND (r.lastMessageId IS NULL OR r.lastMessageId < :messageId)
    """)
    int updateLastMessageIdIfNewer(@Param("roomId") Long roomId, @Param("messageId") Long messageId);

    long countByType(RoomTypeEnum type);

    @Query(
        value = "SELECT DATE(created_at) AS statDate, COUNT(*) AS total FROM rooms WHERE created_at BETWEEN :start AND :end GROUP BY DATE(created_at)",
        nativeQuery = true
    )
    List<Object[]> countNewRoomsGroupedByDate(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}