package com.dienxoaychieu.chat.repositories;

import com.dienxoaychieu.chat.common.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.entities.Notification;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // 1. Lấy toàn bộ thông báo hiển thị cho 1 user (gộp cả thông báo riêng SPECIFIC + thông báo toàn hệ thống ALL)
    // Chỉ lấy thông báo ALL được tạo sau thời điểm user tạo tài khoản (:userCreatedAt)
    @Query(
        value = """
            SELECT n FROM Notification n
            LEFT JOIN FETCH n.sender
            LEFT JOIN NotificationRecipient nr ON nr.notification.id = n.id AND nr.recipient.id = :userId
            WHERE (
                (n.targetType = :specificTarget AND nr.id IS NOT NULL AND nr.isDeleted = false)
                OR
                (n.targetType = :allTarget AND n.createdAt >= :userCreatedAt AND (nr.id IS NULL OR nr.isDeleted = false))
            )
            ORDER BY n.updatedAt DESC
        """,
        countQuery = """
            SELECT COUNT(n) FROM Notification n
            LEFT JOIN NotificationRecipient nr ON nr.notification.id = n.id AND nr.recipient.id = :userId
            WHERE (
                (n.targetType = :specificTarget AND nr.id IS NOT NULL AND nr.isDeleted = false)
                OR
                (n.targetType = :allTarget AND n.createdAt >= :userCreatedAt AND (nr.id IS NULL OR nr.isDeleted = false))
            )
        """
    )
    Page<Notification> findAllForUser(
        @Param("userId") Long userId,
        @Param("userCreatedAt") LocalDateTime userCreatedAt,
        @Param("specificTarget") NotificationTargetEnum specificTarget,
        @Param("allTarget") NotificationTargetEnum allTarget,
        Pageable pageable
    );

    // 2. Lấy danh sách lời mời kết bạn đang chờ xác nhận của user
    @Query(
        value = """
            SELECT n FROM Notification n
            JOIN FETCH n.sender
            JOIN NotificationRecipient nr ON nr.notification.id = n.id
            WHERE nr.recipient.id = :userId
              AND nr.isDeleted = false
              AND n.type = :type
              AND n.status = :status
            ORDER BY n.createdAt DESC
        """,
        countQuery = """
            SELECT COUNT(n) FROM Notification n
            JOIN NotificationRecipient nr ON nr.notification.id = n.id
            WHERE nr.recipient.id = :userId
              AND nr.isDeleted = false
              AND n.type = :type
              AND n.status = :status
        """
    )
    Page<Notification> findPendingFriendRequests(
        @Param("userId") Long userId,
        @Param("type") NotificationTypeEnum type,
        @Param("status") NotificationStatusEnum status,
        Pageable pageable
    );

    // 3. Kiểm tra lời mời kết bạn đang PENDING giữa 2 người (chống gửi trùng)
    @Query("""
        SELECT n FROM Notification n
        JOIN NotificationRecipient nr ON nr.notification.id = n.id
        WHERE n.sender.id = :senderId
          AND nr.recipient.id = :recipientId
          AND n.type = :type
          AND n.status = :status
    """)
    Optional<Notification> findPendingRequestBetweenUsers(
        @Param("senderId") Long senderId,
        @Param("recipientId") Long recipientId,
        @Param("type") NotificationTypeEnum type,
        @Param("status") NotificationStatusEnum status
    );

    // 4. Tìm thông báo tin nhắn chưa đọc của user trong 1 phòng chat (để gom nhóm tin nhắn)
    @Query("""
        SELECT n FROM Notification n
        JOIN NotificationRecipient nr ON nr.notification.id = n.id
        WHERE nr.recipient.id = :recipientId
          AND nr.isRead = false
          AND nr.isDeleted = false
          AND n.type = :type
          AND n.roomId = :roomId
    """)
    Optional<Notification> findUnreadMessageNotificationByRoom(
        @Param("recipientId") Long recipientId,
        @Param("type") NotificationTypeEnum type,
        @Param("roomId") Long roomId
    );

    // 5. Đếm tổng số thông báo chưa đọc của user (cả SPECIFIC lẫn ALL)
    @Query("""
        SELECT COUNT(n) FROM Notification n
        LEFT JOIN NotificationRecipient nr ON nr.notification.id = n.id AND nr.recipient.id = :userId
        WHERE (
            (n.targetType = :specificTarget AND nr.id IS NOT NULL AND nr.isRead = false AND nr.isDeleted = false)
            OR
            (n.targetType = :allTarget AND n.createdAt >= :userCreatedAt AND nr.id IS NULL)
        )
    """)
    long countUnreadForUser(
        @Param("userId") Long userId,
        @Param("userCreatedAt") LocalDateTime userCreatedAt,
        @Param("specificTarget") NotificationTargetEnum specificTarget,
        @Param("allTarget") NotificationTargetEnum allTarget
    );

    // 6. Lấy danh sách thông báo ALL chưa từng có record trong notification_recipients của user (dùng khi bấm "Đọc tất cả")
    @Query("""
        SELECT n FROM Notification n
        LEFT JOIN NotificationRecipient nr ON nr.notification.id = n.id AND nr.recipient.id = :userId
        WHERE n.targetType = :allTarget
          AND n.createdAt >= :userCreatedAt
          AND nr.id IS NULL
    """)
    List<Notification> findUnreadGlobalNotificationsForUser(
        @Param("userId") Long userId,
        @Param("userCreatedAt") LocalDateTime userCreatedAt,
        @Param("allTarget") NotificationTargetEnum allTarget
    );

    // 7: Lấy danh sách thông báo lọc theo NotificationTypeEnum
    @Modifying
    @Query("DELETE FROM Notification n WHERE n.id = :id")
    void hardDeleteById(@Param("id") Long id);

    @Query("""
        SELECT n FROM Notification n
        LEFT JOIN NotificationRecipient nr
            ON nr.notification.id = n.id AND nr.recipient.id = :userId
        WHERE n.type = :type
          AND n.createdAt >= :userCreatedAt
          AND (nr.isDeleted IS NULL OR nr.isDeleted = false)
          AND (
              (n.targetType = :specificTarget AND nr.recipient.id = :userId)
              OR n.targetType = :allTarget
          )
        ORDER BY n.createdAt DESC
    """)
    Page<Notification> findByTypeForUser(
            @Param("userId") Long userId,
            @Param("userCreatedAt") LocalDateTime userCreatedAt,
            @Param("type") NotificationTypeEnum type,
            @Param("specificTarget") NotificationTargetEnum specificTarget,
            @Param("allTarget") NotificationTargetEnum allTarget,
            Pageable pageable
    );

    @Query("""
        SELECT n FROM Notification n
        LEFT JOIN FETCH n.sender
        WHERE n.type = com.dienxoaychieu.chat.common.enums.NotificationTypeEnum.SYSTEM
          AND (:keyword IS NULL OR :keyword = ''
               OR LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%')))
        ORDER BY n.createdAt DESC
    """)
    Page<Notification> findAdminBroadcasts(@Param("keyword") String keyword, Pageable pageable);
}
