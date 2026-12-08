package com.dienxoaychieu.chat.modules.room.domain.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;

@Repository
public interface RoomDetailRepository extends JpaRepository<RoomDetail, Long> {

    // Tìm bản ghi chi tiết thành viên bất kể trạng thái (dùng cho xử lý gia nhập / duyệt lại)
    Optional<RoomDetail> findByRoomIdAndUserId(Long roomId, Long userId);

    // Tìm bản ghi chi tiết thành viên theo trạng thái cụ thể (ví dụ APPROVED hoặc PENDING)
    Optional<RoomDetail> findByRoomIdAndUserIdAndStatus(Long roomId, Long userId, MemberStatusEnum status);

    // Kiểm tra người dùng có bản ghi với trạng thái cụ thể trong phòng hay không
    boolean existsByRoomIdAndUserIdAndStatus(Long roomId, Long userId, MemberStatusEnum status);

    // Lấy danh sách thành viên đã được duyệt (APPROVED) kèm thông tin User
    @Query("""
        SELECT rd FROM RoomDetail rd
        JOIN FETCH rd.user
        WHERE rd.room.id = :roomId
          AND rd.status = com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum.APPROVED
    """)
    List<RoomDetail> findAllByRoomIdWithUser(@Param("roomId") Long roomId);

    // Lấy danh sách bản ghi thành viên trong phòng theo trạng thái cụ thể (phục vụ hàng đợi duyệt)
    @Query("""
        SELECT rd FROM RoomDetail rd
        JOIN FETCH rd.user
        WHERE rd.room.id = :roomId
          AND rd.status = :status
        ORDER BY rd.joinedAt ASC
    """)
    List<RoomDetail> findAllByRoomIdAndStatusWithUser(
            @Param("roomId") Long roomId,
            @Param("status") MemberStatusEnum status
    );

    // Lấy danh sách thành viên theo vai trò và trạng thái (ví dụ lấy ADMIN đang hoạt động để gửi thông báo duyệt)
    @Query("""
        SELECT rd FROM RoomDetail rd
        JOIN FETCH rd.user
        WHERE rd.room.id = :roomId
          AND rd.role = :role
          AND rd.status = :status
    """)
    List<RoomDetail> findAllByRoomIdAndRoleAndStatusWithUser(
            @Param("roomId") Long roomId,
            @Param("role") MemberRoleEnum role,
            @Param("status") MemberStatusEnum status
    );

    // Tìm thành viên còn lại trong phòng chat cá nhân (PRIVATE)
    @Query("""
        SELECT rd FROM RoomDetail rd
        JOIN FETCH rd.user
        WHERE rd.room.id = :roomId
          AND rd.user.id <> :currentUserId
          AND rd.status = com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum.APPROVED
    """)
    Optional<RoomDetail> findOtherMemberInPrivateRoom(
            @Param("roomId") Long roomId,
            @Param("currentUserId") Long currentUserId
    );

    // Đếm số lượng thành viên trong phòng theo trạng thái
    long countByRoomIdAndStatus(Long roomId, MemberStatusEnum status);

    // Đếm số lượng thành viên theo vai trò và trạng thái trong phòng
    long countByRoomIdAndRoleAndStatus(Long roomId, MemberRoleEnum role, MemberStatusEnum status);

    // Xóa bản ghi thành viên theo phòng, người dùng và trạng thái
    void deleteByRoomIdAndUserIdAndStatus(Long roomId, Long userId, MemberStatusEnum status);

    // Xóa hàng loạt bản ghi thành viên theo danh sách userId (tránh N+1 query)
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        DELETE FROM RoomDetail rd
        WHERE rd.room.id = :roomId
          AND rd.user.id IN :userIds
          AND rd.status = :status
    """)
    void deleteAllByRoomIdAndUserIdsAndStatus(
            @Param("roomId") Long roomId,
            @Param("userIds") Collection<Long> userIds,
            @Param("status") MemberStatusEnum status
    );

    // Cập nhật ID tin nhắn đã đọc cuối cùng nếu lớn hơn giá trị hiện tại
    @Modifying(clearAutomatically = true)
    @Query("""
        UPDATE RoomDetail rd
        SET rd.lastReadMessageId = :lastReadMessageId
        WHERE rd.room.id = :roomId
          AND rd.user.id = :userId
          AND rd.status = com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum.APPROVED
          AND (rd.lastReadMessageId IS NULL OR rd.lastReadMessageId < :lastReadMessageId)
    """)
    int updateLastReadMessageIdIfNewer(
            @Param("roomId") Long roomId,
            @Param("userId") Long userId,
            @Param("lastReadMessageId") Long lastReadMessageId
    );

    // Đếm tổng số phòng mà người dùng đã tham gia hợp lệ
    long countByUserIdAndStatus(Long userId, MemberStatusEnum status);

    // Lấy toàn bộ thành viên đã duyệt của nhiều phòng trong một truy vấn (tránh N+1 query)
    @Query("""
        SELECT rd FROM RoomDetail rd
        JOIN FETCH rd.user
        WHERE rd.room.id IN :roomIds
          AND rd.status = com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum.APPROVED
    """)
    List<RoomDetail> findAllByRoomIdsWithUser(@Param("roomIds") Collection<Long> roomIds);

    // Đếm số lượng thành viên đã duyệt theo lô roomIds (phục vụ quản trị phòng chat)
    @Query("""
        SELECT rd.room.id, COUNT(rd.id)
        FROM RoomDetail rd
        WHERE rd.room.id IN :roomIds
          AND rd.status = com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum.APPROVED
        GROUP BY rd.room.id
    """)
    List<Object[]> countApprovedMembersByRoomIds(@Param("roomIds") Collection<Long> roomIds);
}
