package com.dienxoaychieu.chat.modules.room.api.dto.response;

import com.dienxoaychieu.chat.modules.room.domain.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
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

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String avatar;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private MemberRoleEnum role;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private MemberStatusEnum status;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean isMuted;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private LocalDateTime mutedUntil;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime joinedAt;
}
