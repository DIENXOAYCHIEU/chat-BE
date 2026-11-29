package com.dienxoaychieu.chat.repositories;

import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
import com.dienxoaychieu.chat.entities.NotificationRecipient;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Collection;
import java.util.List;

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

}
