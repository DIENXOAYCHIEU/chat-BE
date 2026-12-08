package com.dienxoaychieu.chat.modules.room.domain.entity;

import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum;

@Entity
@Table(
    name = "room_details",
    uniqueConstraints = @UniqueConstraint(
        name = "uk_room_user",
        columnNames = {"room_id", "user_id"}
    )
)
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RoomDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "status", nullable = false, length = 20)
    private MemberStatusEnum status = MemberStatusEnum.APPROVED;

    @Enumerated(EnumType.STRING)
    @Builder.Default
    @Column(name = "role", nullable = false, length = 20)
    private MemberRoleEnum role = MemberRoleEnum.MEMBER;

    @Column(name = "last_read_message_id")
    private Long lastReadMessageId;

    @Builder.Default
    @Column(name = "is_muted", nullable = false)
    private boolean isMuted = false;

    @Column(name = "muted_until")
    private LocalDateTime mutedUntil;

    @Builder.Default
    @Column(name = "notifications_muted", nullable = false)
    private boolean notificationsMuted = false;

    @Column(name = "notifications_muted_until")
    private LocalDateTime notificationsMutedUntil;

    @CreatedDate
    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt;

    // Kiểm tra thành viên có đang bị ADMIN phòng khóa quyền nhắn tin hay không
    public boolean isChatLocked() {
        if (!this.isMuted) {
            return false;
        }
        return this.mutedUntil == null || LocalDateTime.now().isBefore(this.mutedUntil);
    }

    // Kiểm tra người dùng có đang tự tắt thông báo cho phòng này hay không
    public boolean isNotificationsSilenced() {
        if (!this.notificationsMuted) {
            return false;
        }
        return this.notificationsMutedUntil == null || LocalDateTime.now().isBefore(this.notificationsMutedUntil);
    }
}
