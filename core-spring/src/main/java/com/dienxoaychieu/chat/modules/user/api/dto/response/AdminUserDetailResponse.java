package com.dienxoaychieu.chat.modules.user.api.dto.response;

import com.dienxoaychieu.chat.modules.user.domain.enums.RoleEnum;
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
public class AdminUserDetailResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String bio;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String avatarUrl;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String backgroundUrl;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private RoleEnum role;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean isVerified;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean isLocked;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private LocalDateTime lockedUntil;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String lockReason;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean isDeleted;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private LocalDateTime deletedAt;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private long totalRoomsJoined;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private long totalMessagesSent;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private long violationCount;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private LocalDateTime lastActiveAt;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createdAt;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime updatedAt;
}
