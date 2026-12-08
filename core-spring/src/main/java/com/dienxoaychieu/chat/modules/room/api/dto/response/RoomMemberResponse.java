package com.dienxoaychieu.chat.modules.room.api.dto.response;

import com.dienxoaychieu.chat.modules.room.domain.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomMemberResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long userId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String email;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String avatar;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private MemberRoleEnum role;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private MemberStatusEnum status;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean isMuted;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private LocalDateTime mutedUntil;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean notificationsMuted;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private LocalDateTime notificationsMutedUntil;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean isOnline;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private LocalDateTime lastActiveAt;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime joinedAt;
}
