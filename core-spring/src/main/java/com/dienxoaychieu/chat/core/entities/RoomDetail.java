package com.dienxoaychieu.chat.core.entities;

import com.dienxoaychieu.chat.common.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.common.enums.MemberStatusEnum;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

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

    @CreatedDate
    @Column(name = "joined_at", nullable = false, updatable = false)
    private LocalDateTime joinedAt;

    public boolean isChatLocked() {
        if (!this.isMuted) {
            return false;
        }
        return this.mutedUntil == null || LocalDateTime.now().isBefore(this.mutedUntil);
    }
}
