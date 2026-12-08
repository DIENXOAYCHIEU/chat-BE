package com.dienxoaychieu.chat.modules.room.domain.repository;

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
import com.dienxoaychieu.chat.modules.room.domain.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    // Tìm phòng chat cá nhân (PRIVATE) đã tồn tại giữa 2 người dùng
    @Query("""
        SELECT r FROM Room r
        JOIN r.roomDetails rd1
        JOIN r.roomDetails rd2
        WHERE r.type = :type
          AND rd1.user.id = :userId1
          AND rd1.status = com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum.APPROVED
          AND rd2.user.id = :userId2
          AND rd2.status = com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum.APPROVED
    """)
    Optional<Room> findPrivateRoomBetweenUsers(
            @Param("userId1") Long userId1,
            @Param("userId2") Long userId2,
            @Param("type") RoomTypeEnum type
    );

    // Lấy danh sách tất cả phòng chat của một người dùng (sắp xếp theo hoạt động mới nhất)
    @Query("""
        SELECT r FROM Room r
        JOIN r.roomDetails rd
        WHERE rd.user.id = :userId
          AND rd.status = com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum.APPROVED
        ORDER BY r.updatedAt DESC
    """)
    Page<Room> findRoomsByUserId(@Param("userId") Long userId, Pageable pageable);

    // Lấy danh sách phòng chat của một người dùng lọc theo loại phòng (PRIVATE / GROUP)
    @Query("""
        SELECT r FROM Room r
        JOIN r.roomDetails rd
        WHERE rd.user.id = :userId
          AND rd.status = com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum.APPROVED
          AND r.type = :type
        ORDER BY r.updatedAt DESC
    """)
    Page<Room> findRoomsByUserId(
            @Param("userId") Long userId,
            @Param("type") RoomTypeEnum type,
            Pageable pageable
    );

    // Tìm kiếm phòng chat của user theo tên nhóm hoặc tên thành viên khác trong phòng
    @Query(
        value = """
            SELECT DISTINCT r FROM Room r
            JOIN r.roomDetails rd
            JOIN r.roomDetails rdSearch
            WHERE rd.user.id = :userId
              AND rd.status = com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum.APPROVED
              AND rdSearch.status = com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum.APPROVED
              AND (
                  LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR (rdSearch.user.id <> :userId AND LOWER(rdSearch.user.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
              )
            ORDER BY r.updatedAt DESC
        """,
        countQuery = """
            SELECT COUNT(DISTINCT r.id) FROM Room r
            JOIN r.roomDetails rd
            JOIN r.roomDetails rdSearch
            WHERE rd.user.id = :userId
              AND rd.status = com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum.APPROVED
              AND rdSearch.status = com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum.APPROVED
              AND (
                  LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR (rdSearch.user.id <> :userId AND LOWER(rdSearch.user.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
              )
        """
    )
    Page<Room> searchUserRoomsByName(
            @Param("userId") Long userId,
            @Param("keyword") String keyword,
            Pageable pageable
    );

    // Cập nhật ID tin nhắn cuối cùng và thời gian hoạt động nếu tin nhắn mới hơn
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE Room r
        SET r.lastMessageId = :messageId, r.updatedAt = CURRENT_TIMESTAMP
        WHERE r.id = :roomId
          AND (r.lastMessageId IS NULL OR r.lastMessageId < :messageId)
    """)
    int updateLastMessageIdIfNewer(@Param("roomId") Long roomId, @Param("messageId") Long messageId);

    // Lọc danh sách phòng chat toàn hệ thống cho Admin (theo từ khóa, loại phòng, trạng thái khóa, số lượng thành viên)
    @Query(
        value = """
            SELECT r FROM Room r
            WHERE (:keyword IS NULL OR :keyword = '' OR LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:type IS NULL OR r.type = :type)
              AND (:isLocked IS NULL OR r.isLocked = :isLocked)
              AND (:minMembers IS NULL OR (
                  SELECT COUNT(rd1) FROM RoomDetail rd1
                  WHERE rd1.room.id = r.id AND rd1.status = com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum.APPROVED
              ) >= :minMembers)
              AND (:maxMembers IS NULL OR (
                  SELECT COUNT(rd2) FROM RoomDetail rd2
                  WHERE rd2.room.id = r.id AND rd2.status = com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum.APPROVED
              ) <= :maxMembers)
        """,
        countQuery = """
            SELECT COUNT(r) FROM Room r
            WHERE (:keyword IS NULL OR :keyword = '' OR LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:type IS NULL OR r.type = :type)
              AND (:isLocked IS NULL OR r.isLocked = :isLocked)
              AND (:minMembers IS NULL OR (
                  SELECT COUNT(rd1) FROM RoomDetail rd1
                  WHERE rd1.room.id = r.id AND rd1.status = com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum.APPROVED
              ) >= :minMembers)
              AND (:maxMembers IS NULL OR (
                  SELECT COUNT(rd2) FROM RoomDetail rd2
                  WHERE rd2.room.id = r.id AND rd2.status = com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum.APPROVED
              ) <= :maxMembers)
        """
    )
    Page<Room> adminFilterRooms(
            @Param("keyword") String keyword,
            @Param("type") RoomTypeEnum type,
            @Param("isLocked") Boolean isLocked,
            @Param("minMembers") Long minMembers,
            @Param("maxMembers") Long maxMembers,
            Pageable pageable
    );

    // Đếm tổng số phòng theo loại (phục vụ thống kê Dashboard)
    long countByType(RoomTypeEnum type);

    // Thống kê số lượng phòng tạo mới theo từng ngày trong khoảng thời gian
    @Query(
        value = "SELECT DATE(created_at) AS statDate, COUNT(*) AS total FROM rooms WHERE created_at BETWEEN :start AND :end GROUP BY DATE(created_at)",
        nativeQuery = true
    )
    List<Object[]> countNewRoomsGroupedByDate(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );
}
