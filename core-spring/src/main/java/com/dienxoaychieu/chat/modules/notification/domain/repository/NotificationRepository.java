package com.dienxoaychieu.chat.modules.notification.domain.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.modules.notification.domain.entity.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.entity.NotificationRecipient;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // 1. Lấy toàn bộ thông báo hiển thị cho 1 user (SPECIFIC + ALL sau thời điểm tạo tài khoản)
    @Query(
        value = """
            SELECT n.* FROM notifications n
            LEFT JOIN notification_recipients nr ON nr.notification_id = n.id AND nr.recipient_id = :userId
            WHERE n.deleted_at IS NULL
              AND (
                  (n.target_type = :#{#specificTarget.name()} AND nr.id IS NOT NULL AND nr.deleted_at IS NULL)
                  OR
                  (n.target_type = :#{#allTarget.name()} AND n.created_at >= :userCreatedAt AND (nr.id IS NULL OR nr.deleted_at IS NULL))
              )
            ORDER BY n.updated_at DESC
        """,
        countQuery = """
            SELECT COUNT(n.id) FROM notifications n
            LEFT JOIN notification_recipients nr ON nr.notification_id = n.id AND nr.recipient_id = :userId
            WHERE n.deleted_at IS NULL
              AND (
                  (n.target_type = :#{#specificTarget.name()} AND nr.id IS NOT NULL AND nr.deleted_at IS NULL)
                  OR
                  (n.target_type = :#{#allTarget.name()} AND n.created_at >= :userCreatedAt AND (nr.id IS NULL OR nr.deleted_at IS NULL))
              )
        """,
        nativeQuery = true
    )
    Page<Notification> findAllForUser(
        @Param("userId") Long userId,
        @Param("userCreatedAt") LocalDateTime userCreatedAt,
        @Param("specificTarget") NotificationTargetEnum specificTarget,
        @Param("allTarget") NotificationTargetEnum allTarget,
        Pageable pageable
    );

    // 2. Lấy danh sách lời mời kết bạn đang chờ xác nhận của user
    @EntityGraph(attributePaths = {"sender"})
    @Query(
        value = """
            SELECT n FROM Notification n
            JOIN NotificationRecipient nr ON nr.notification.id = n.id
            WHERE nr.recipient.id = :userId
              AND n.type = :type
              AND n.status = :status
            ORDER BY n.createdAt DESC
        """,
        countQuery = """
            SELECT COUNT(n) FROM Notification n
            JOIN NotificationRecipient nr ON nr.notification.id = n.id
            WHERE nr.recipient.id = :userId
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
          AND n.type = :type
          AND n.roomId = :roomId
    """)
    Optional<Notification> findUnreadMessageNotificationByRoom(
        @Param("recipientId") Long recipientId,
        @Param("type") NotificationTypeEnum type,
        @Param("roomId") Long roomId
    );

    // 5. Đếm tổng số thông báo chưa đọc của user (bao quát cả trường hợp ALL đã có record nr nhưng isRead = false)
    @Query(
        value = """
            SELECT COUNT(n.id) FROM notifications n
            LEFT JOIN notification_recipients nr ON nr.notification_id = n.id AND nr.recipient_id = :userId
            WHERE n.deleted_at IS NULL
              AND (
                  (n.target_type = :#{#specificTarget.name()} AND nr.id IS NOT NULL AND nr.is_read = FALSE AND nr.deleted_at IS NULL)
                  OR
                  (n.target_type = :#{#allTarget.name()} AND n.created_at >= :userCreatedAt AND (nr.id IS NULL OR (nr.is_read = FALSE AND nr.deleted_at IS NULL)))
              )
        """,
        nativeQuery = true
    )
    long countUnreadForUser(
        @Param("userId") Long userId,
        @Param("userCreatedAt") LocalDateTime userCreatedAt,
        @Param("specificTarget") NotificationTargetEnum specificTarget,
        @Param("allTarget") NotificationTargetEnum allTarget
    );

    // 6. Lấy danh sách thông báo ALL chưa từng có record trong notification_recipients của user (dùng khi bấm "Đọc tất cả")
    @Query(
        value = """
            SELECT n.* FROM notifications n
            LEFT JOIN notification_recipients nr ON nr.notification_id = n.id AND nr.recipient_id = :userId
            WHERE n.deleted_at IS NULL
              AND n.target_type = :#{#allTarget.name()}
              AND n.created_at >= :userCreatedAt
              AND nr.id IS NULL
        """,
        nativeQuery = true
    )
    List<Notification> findUnreadGlobalNotificationsForUser(
        @Param("userId") Long userId,
        @Param("userCreatedAt") LocalDateTime userCreatedAt,
        @Param("allTarget") NotificationTargetEnum allTarget
    );

    // 7. Xóa cứng thông báo theo ID
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Notification n WHERE n.id = :id")
    void hardDeleteById(@Param("id") Long id);

    // 8. Lấy danh sách thông báo lọc theo NotificationTypeEnum
    @Query(
        value = """
            SELECT n.* FROM notifications n
            LEFT JOIN notification_recipients nr ON nr.notification_id = n.id AND nr.recipient_id = :userId
            WHERE n.deleted_at IS NULL
              AND n.type = :#{#type.name()}
              AND (
                  (n.target_type = :#{#specificTarget.name()} AND nr.id IS NOT NULL AND nr.deleted_at IS NULL)
                  OR
                  (n.target_type = :#{#allTarget.name()} AND n.created_at >= :userCreatedAt AND (nr.id IS NULL OR nr.deleted_at IS NULL))
              )
            ORDER BY n.updated_at DESC
        """,
        countQuery = """
            SELECT COUNT(n.id) FROM notifications n
            LEFT JOIN notification_recipients nr ON nr.notification_id = n.id AND nr.recipient_id = :userId
            WHERE n.deleted_at IS NULL
              AND n.type = :#{#type.name()}
              AND (
                  (n.target_type = :#{#specificTarget.name()} AND nr.id IS NOT NULL AND nr.deleted_at IS NULL)
                  OR
                  (n.target_type = :#{#allTarget.name()} AND n.created_at >= :userCreatedAt AND (nr.id IS NULL OR nr.deleted_at IS NULL))
              )
        """,
        nativeQuery = true
    )
    Page<Notification> findByTypeForUser(
        @Param("userId") Long userId,
        @Param("userCreatedAt") LocalDateTime userCreatedAt,
        @Param("type") NotificationTypeEnum type,
        @Param("specificTarget") NotificationTargetEnum specificTarget,
        @Param("allTarget") NotificationTargetEnum allTarget,
        Pageable pageable
    );

    // 9. Lấy danh sách thông báo Admin đã phát hành (dùng cho AdminNotificationQueryService)
    @EntityGraph(attributePaths = {"sender"})
    @Query(
        value = """
            SELECT n FROM Notification n
            WHERE n.type = com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTypeEnum.SYSTEM
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY n.createdAt DESC
        """,
        countQuery = """
            SELECT COUNT(n) FROM Notification n
            WHERE n.type = com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTypeEnum.SYSTEM
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(n.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(n.content) LIKE LOWER(CONCAT('%', :keyword, '%')))
        """
    )
    Page<Notification> findAdminBroadcasts(
        @Param("keyword") String keyword,
        Pageable pageable
    );
}
