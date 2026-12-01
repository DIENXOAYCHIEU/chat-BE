package com.dienxoaychieu.chat.repositories;

import com.dienxoaychieu.chat.common.enums.NotificationStatusEnum; // Đã bổ sung import
import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.entities.NotificationRecipient;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationRecipientRepository extends JpaRepository<NotificationRecipient, Long> {

    Optional<NotificationRecipient> findByNotificationIdAndRecipientId(Long notificationId, Long recipientId);

    @Query("""
        SELECT nr FROM NotificationRecipient nr
        JOIN FETCH nr.notification
        JOIN FETCH nr.recipient
        WHERE nr.recipient.id IN :recipientIds
          AND nr.isRead = false
          AND nr.isDeleted = false
          AND nr.notification.type = :type
          AND nr.notification.roomId = :roomId
    """)
    List<NotificationRecipient> findUnreadMessageStatesByRoom(
        @Param("roomId") Long roomId,
        @Param("type") NotificationTypeEnum type,
        @Param("recipientIds") Collection<Long> recipientIds
    );

    // Đánh dấu tất cả thông báo cá nhân đã có record là đã đọc
    @Modifying
    @Query("""
        UPDATE NotificationRecipient nr
        SET nr.isRead = true, nr.readAt = CURRENT_TIMESTAMP
        WHERE nr.recipient.id = :userId AND nr.isRead = false
    """)
    int markAllExistingAsRead(@Param("userId") Long userId);

    // Tự động đánh dấu đã đọc thông báo tin nhắn khi user mở phòng chat
    @Modifying
    @Query("""
        UPDATE NotificationRecipient nr
        SET nr.isRead = true, nr.readAt = CURRENT_TIMESTAMP
        WHERE nr.recipient.id = :userId
          AND nr.isRead = false
          AND nr.notification.id IN (
              SELECT n.id FROM Notification n
              WHERE n.type = :type AND n.roomId = :roomId
          )
    """)
    int markRoomMessageNotificationsAsRead(
        @Param("userId") Long userId,
        @Param("type") NotificationTypeEnum type,
        @Param("roomId") Long roomId
    );

    // Lấy danh sách trạng thái đọc của user theo tập hợp các notificationId (tránh N+1 query)
    @Query("""
        SELECT nr FROM NotificationRecipient nr
        WHERE nr.recipient.id = :userId
          AND nr.notification.id IN :notificationIds
    """)
    List<NotificationRecipient> findAllByUserIdAndNotificationIds(
        @Param("userId") Long userId,
        @Param("notificationIds") Collection<Long> notificationIds
    );

    // Tìm bản ghi lời mời kết bạn đang chờ (dùng để thu hồi/xử lý)
    @Query("""
        SELECT nr FROM NotificationRecipient nr
        JOIN FETCH nr.notification n
        WHERE n.sender.id = :senderId
          AND nr.recipient.id = :recipientId
          AND n.type = :type
          AND n.status = :status
          AND nr.isDeleted = false
    """)
    Optional<NotificationRecipient> findPendingFriendRequest(
        @Param("senderId") Long senderId,
        @Param("recipientId") Long recipientId,
        @Param("type") NotificationTypeEnum type,
        @Param("status") NotificationStatusEnum status
    );

    // BỔ SUNG MỚI: Lấy danh sách ID người nhận mà senderId đã gửi lời mời và đang PENDING
    @Query("""
        SELECT nr.recipient.id FROM NotificationRecipient nr
        JOIN nr.notification n
        WHERE n.sender.id = :senderId
          AND n.type = :type
          AND n.status = :status
          AND nr.isDeleted = false
    """)
    List<Long> findPendingRecipientIdsBySenderId(
        @Param("senderId") Long senderId,
        @Param("type") NotificationTypeEnum type,
        @Param("status") NotificationStatusEnum status
    );

    @Modifying
    @Query("DELETE FROM NotificationRecipient nr WHERE nr.id = :id")
    void hardDeleteById(@Param("id") Long id);

    // Trong NotificationRecipientRepository.java (đếm tổng người nhận & số người đã đọc của 1 thông báo)
    long countByNotificationId(Long notificationId);

    long countByNotificationIdAndIsReadTrue(Long notificationId);

    @Modifying
    @Query("DELETE FROM NotificationRecipient nr WHERE nr.notification.id = :notificationId")
    void deleteAllByNotificationId(@Param("notificationId") Long notificationId);
}
