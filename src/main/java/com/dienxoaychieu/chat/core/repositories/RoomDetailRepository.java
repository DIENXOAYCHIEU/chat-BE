package com.dienxoaychieu.chat.core.repositories;

import com.dienxoaychieu.chat.common.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface RoomDetailRepository extends JpaRepository<RoomDetail, Long> {

    Optional<RoomDetail> findByRoomIdAndUserId(Long roomId, Long userId);

    boolean existsByRoomIdAndUserId(Long roomId, Long userId);

    @Query("""
        SELECT rd FROM RoomDetail rd
        JOIN FETCH rd.user
        WHERE rd.room.id = :roomId
    """)
    List<RoomDetail> findAllByRoomIdWithUser(@Param("roomId") Long roomId);

    @Query("""
        SELECT rd FROM RoomDetail rd
        JOIN FETCH rd.user
        WHERE rd.room.id = :roomId
          AND rd.user.id <> :currentUserId
    """)
    Optional<RoomDetail> findOtherMemberInPrivateRoom(
            @Param("roomId") Long roomId,
            @Param("currentUserId") Long currentUserId
    );

    long countByRoomId(Long roomId);

    long countByRoomIdAndRole(Long roomId, MemberRoleEnum role);

    void deleteByRoomIdAndUserId(Long roomId, Long userId);

    @Modifying(clearAutomatically = true)
    @Query("""
        UPDATE RoomDetail rd 
        SET rd.lastReadMessageId = :lastReadMessageId 
        WHERE rd.room.id = :roomId 
          AND rd.user.id = :userId 
          AND (rd.lastReadMessageId IS NULL OR rd.lastReadMessageId < :lastReadMessageId)
    """)
    int updateLastReadMessageIdIfNewer(
            @Param("roomId") Long roomId,
            @Param("userId") Long userId,
            @Param("lastReadMessageId") Long lastReadMessageId
    );

    long countByUserId(Long userId);

}
