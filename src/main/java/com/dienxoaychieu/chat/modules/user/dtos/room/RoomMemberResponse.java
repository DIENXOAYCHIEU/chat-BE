package com.dienxoaychieu.chat.modules.user.dtos.room;

import com.dienxoaychieu.chat.common.enums.MemberRoleEnum;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomMemberResponse {

    private Long userId;
    private String username;
    private String phone;
    private String avatar;
    private String nickname;
    private String name;
    private MemberRoleEnum role;
    private Boolean isMuted;
    private LocalDateTime mutedUntil;
    private LocalDateTime joinedAt;
}
