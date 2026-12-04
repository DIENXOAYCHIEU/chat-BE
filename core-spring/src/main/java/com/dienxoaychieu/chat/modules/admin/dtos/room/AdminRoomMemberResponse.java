package com.dienxoaychieu.chat.modules.admin.dtos.room;

import com.dienxoaychieu.chat.core.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.core.enums.MemberStatusEnum;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminRoomMemberResponse {

    private Long userId;
    private String username;
    private String name;
    private String email;
    private String avatar;
    private MemberRoleEnum role;
    private MemberStatusEnum status;
    private boolean isMuted;
    private LocalDateTime mutedUntil;
    private LocalDateTime joinedAt;
}
