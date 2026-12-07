package com.dienxoaychieu.chat.modules.room.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomInviteResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long roomId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String code;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long createdById;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String createdByName;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private LocalDateTime expiresAt;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private Integer maxUses;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private int usedCount;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean isActive;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean isValid;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createdAt;
}
