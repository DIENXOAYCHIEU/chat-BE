package com.dienxoaychieu.chat.modules.user.dtos.room.member;

import com.dienxoaychieu.chat.core.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.core.enums.MemberStatusEnum;
import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomMemberResponse {

    private Long userId;
    private String username;
    private String email;
    private String avatar;
    private String name;
    private MemberRoleEnum role;
    private MemberStatusEnum status;
    private Boolean isMuted;
    private LocalDateTime mutedUntil;
    private Boolean notificationsMuted;
    private LocalDateTime notificationsMutedUntil;
    private Boolean isOnline;
    private LocalDateTime lastActiveAt;
    private LocalDateTime joinedAt;
}
