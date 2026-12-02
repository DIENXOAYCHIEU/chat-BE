package com.dienxoaychieu.chat.core.entities;

import com.dienxoaychieu.chat.common.enums.MemberRoleEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "room_details")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "nickname")
    private String nickname;

    @Column(name = "role", nullable = false)
    @Builder.Default
    private MemberRoleEnum role = MemberRoleEnum.MEMBER;

    @Column(name = "last_read_message_id")
    private Long lastReadMessageId;

    @CreationTimestamp
    @Column(name = "joined_at", updatable = false)
    private LocalDateTime joinedAt;

    @Column(name = "is_muted")
    @Builder.Default
    private Boolean isMuted = false;

    @Column(name = "muted_until")
    private LocalDateTime mutedUntil;

    public boolean isChatLocked() {
        if (Boolean.FALSE.equals(this.isMuted)) {
            return false;
        }
        return this.mutedUntil == null || LocalDateTime.now().isBefore(this.mutedUntil);
    }
}
