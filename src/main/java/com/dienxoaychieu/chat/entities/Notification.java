package com.dienxoaychieu.chat.entities;

import com.dienxoaychieu.chat.common.enums.NotificationStatusEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTargetEnum;
import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@SQLDelete(sql = "UPDATE notifications SET deleted_at = NOW() WHERE id = ?")
@SQLRestriction("deleted_at IS NULL")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id")
    private User sender;

    @Builder.Default
    @Column(name = "target_type", nullable = false, length = 20)
    private NotificationTargetEnum targetType = NotificationTargetEnum.SPECIFIC;

    @Builder.Default
    @Column(name = "type", nullable = false, length = 30)
    private NotificationTypeEnum type = NotificationTypeEnum.SYSTEM;

    @Builder.Default
    @Column(name = "status", nullable = false, length = 20)
    private NotificationStatusEnum status = NotificationStatusEnum.NONE;

    @Column(name = "title", length = 150)
    private String title;

    @Column(name = "content", nullable = false, length = 500)
    private String content;

    @Column(name = "room_id")
    private Long roomId;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;
}
