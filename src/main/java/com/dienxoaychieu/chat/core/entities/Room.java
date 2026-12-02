package com.dienxoaychieu.chat.core.entities;

import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rooms")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "type", nullable = false)
    @Builder.Default
    private RoomTypeEnum type = RoomTypeEnum.PRIVATE;

    @Column(name = "avatar_url")
    private String avatarUrl;

    @Column(name = "bg_url")
    private String bgUrl;

    @Column(name = "last_message_id")
    private Long lastMessageId;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<RoomDetail> roomDetails = new ArrayList<>();

    @Builder.Default
    @Column(name = "is_locked", nullable = false)
    private boolean isLocked = false;

    @Column(name = "lock_reason", length = 500)
    private String lockReason;
}
