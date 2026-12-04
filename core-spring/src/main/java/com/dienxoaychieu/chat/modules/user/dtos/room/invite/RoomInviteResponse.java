package com.dienxoaychieu.chat.modules.user.dtos.room.invite;

import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomInviteResponse {

    private Long id;
    private Long roomId;
    private String code;
    private Long createdById;
    private String createdByName;
    private LocalDateTime expiresAt;
    private Integer maxUses;
    private int usedCount;
    private boolean isActive;
    private boolean isValid;
    private LocalDateTime createdAt;
}
