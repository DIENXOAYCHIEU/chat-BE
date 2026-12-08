package com.dienxoaychieu.chat.modules.notification.domain.repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.modules.notification.domain.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.modules.notification.domain.entity.Notification;
import com.dienxoaychieu.chat.modules.notification.domain.entity.NotificationRecipient;

@Repository
public interface NotificationRecipientRepository extends JpaRepository<NotificationRecipient, Long> {

    // Tìm bản ghi trạng thái nhận thông báo của một user cụ thể
    Optional<NotificationRecipient> findByNotificationIdAndRecipientId(Long notificationId, Long recipientId);

    // Lấy danh sách thông báo tin nhắn chưa đọc trong một phòng của nhiều người nhận
    @Query("""
        SELECT nr FROM NotificationRecipient nr
        JOIN FETCH nr.notification
        JOIN FETCH nr.recipient
        WHERE nr.recipient.id IN :recipientIds
          AND nr.isRead = false
          AND nr.notification.type = :type
          AND nr.notification.roomId = :roomId
    """)
    List<NotificationRecipient> findUnreadMessageStatesByRoom(
        @Param("roomId") Long roomId,
        @Param("type") NotificationTypeEnum type,
        @Param("recipientIds") Collection<Long> recipientIds
    );

    // Đánh dấu tất cả thông báo cá nhân chưa đọc và chưa xóa mềm là đã đọc
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE NotificationRecipient nr
        SET nr.isRead = true, nr.readAt = CURRENT_TIMESTAMP
        WHERE nr.recipient.id = :userId
          AND nr.isRead = false
          AND nr.deletedAt IS NULL
    """)
    int markAllExistingAsRead(@Param("userId") Long userId);

    // Tự động đánh dấu đã đọc thông báo tin nhắn / nhắc tên khi user mở phòng chat
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        UPDATE NotificationRecipient nr
        SET nr.isRead = true, nr.readAt = CURRENT_TIMESTAMP
        WHERE nr.recipient.id = :userId
          AND nr.isRead = false
          AND nr.deletedAt IS NULL
          AND nr.notification.id IN (
              SELECT n.id FROM Notification n
              WHERE n.type IN :types AND n.roomId = :roomId
          )
    """)
    int markRoomMessageNotificationsAsRead(
        @Param("userId") Long userId,
        @Param("types") Collection<NotificationTypeEnum> types,
        @Param("roomId") Long roomId
    );

    // Lấy danh sách trạng thái đọc của user theo tập hợp notificationId (tránh N+1 query)
    @Query("""
        SELECT nr FROM NotificationRecipient nr
        WHERE nr.recipient.id = :userId
          AND nr.notification.id IN :notificationIds
    """)
    List<NotificationRecipient> findAllByUserIdAndNotificationIds(
        @Param("userId") Long userId,
        @Param("notificationIds") Collection<Long> notificationIds
    );

    // Tìm bản ghi lời mời kết bạn đang chờ xử lý giữa 2 người dùng
    @Query("""
        SELECT nr FROM NotificationRecipient nr
        JOIN FETCH nr.notification n
        WHERE n.sender.id = :senderId
          AND nr.recipient.id = :recipientId
          AND n.type = :type
          AND n.status = :status
    """)
    Optional<NotificationRecipient> findPendingFriendRequest(
        @Param("senderId") Long senderId,
        @Param("recipientId") Long recipientId,
        @Param("type") NotificationTypeEnum type,
        @Param("status") NotificationStatusEnum status
    );

    // Lấy danh sách ID người nhận mà senderId đã gửi lời mời và đang chờ phản hồi
    @Query("""
        SELECT nr.recipient.id FROM NotificationRecipient nr
        JOIN nr.notification n
        WHERE n.sender.id = :senderId
          AND n.type = :type
          AND n.status = :status
    """)
    List<Long> findPendingRecipientIdsBySenderId(
        @Param("senderId") Long senderId,
        @Param("type") NotificationTypeEnum type,
        @Param("status") NotificationStatusEnum status
    );

    // Xóa cứng một bản ghi người nhận thông báo theo ID
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM NotificationRecipient nr WHERE nr.id = :id")
    void hardDeleteById(@Param("id") Long id);

    // Thống kê tổng người nhận & số người đã đọc theo lô notificationIds (tránh N+1 query cho Admin)
    @Query("""
        SELECT nr.notification.id, COUNT(nr.id), SUM(CASE WHEN nr.isRead = true THEN 1 ELSE 0 END)
        FROM NotificationRecipient nr
        WHERE nr.notification.id IN :notificationIds
        GROUP BY nr.notification.id
    """)
    List<Object[]> getStatsByNotificationIds(@Param("notificationIds") List<Long> notificationIds);

    // Lấy danh sách username của người nhận để gửi sự kiện thu hồi realtime
    @Query("SELECT nr.recipient.username FROM NotificationRecipient nr WHERE nr.notification.id = :notificationId")
    List<String> findRecipientUsernamesByNotificationId(@Param("notificationId") Long notificationId);

    // Xóa cứng hàng loạt bản ghi người nhận theo notificationId
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM NotificationRecipient nr WHERE nr.notification.id = :notificationId")
    void deleteAllByNotificationId(@Param("notificationId") Long notificationId);
}
