package com.dienxoaychieu.chat.modules.room.domain.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomInvite;

@Repository
public interface RoomInviteRepository extends JpaRepository<RoomInvite, Long> {

    // Kiểm tra mã mời đã tồn tại chưa
    boolean existsByCode(String code);

    // Tìm mã mời kèm thông tin phòng và người tạo theo code
    @Query("""
        SELECT ri FROM RoomInvite ri
        JOIN FETCH ri.room
        JOIN FETCH ri.createdBy
        WHERE ri.code = :code
    """)
    Optional<RoomInvite> findWithRoomByCode(@Param("code") String code);

    // Lấy danh sách mã mời của một phòng (mới nhất lên đầu)
    @Query("""
        SELECT ri FROM RoomInvite ri
        JOIN FETCH ri.createdBy
        WHERE ri.room.id = :roomId
        ORDER BY ri.createdAt DESC
    """)
    List<RoomInvite> findAllByRoomIdOrderByCreatedAtDesc(@Param("roomId") Long roomId);

    // Tìm mã mời theo ID và Room ID để kiểm tra quyền thu hồi
    Optional<RoomInvite> findByIdAndRoomId(Long id, Long roomId);

    // Tăng lượt sử dụng lên 1 một cách nguyên tử nếu link mời vẫn còn hiệu lực
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE RoomInvite ri
        SET ri.usedCount = ri.usedCount + 1
        WHERE ri.id = :inviteId
          AND ri.isActive = true
          AND (ri.expiresAt IS NULL OR ri.expiresAt > :now)
          AND (ri.maxUses IS NULL OR ri.usedCount < ri.maxUses)
    """)
    int incrementUsedCountIfValid(@Param("inviteId") Long inviteId, @Param("now") LocalDateTime now);

    // Xóa toàn bộ mã mời thuộc một phòng khi giải tán nhóm
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM RoomInvite ri WHERE ri.room.id = :roomId")
    void deleteAllByRoomId(@Param("roomId") Long roomId);
}
