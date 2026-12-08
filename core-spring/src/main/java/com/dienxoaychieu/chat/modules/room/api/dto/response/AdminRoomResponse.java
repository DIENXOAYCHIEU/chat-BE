package com.dienxoaychieu.chat.modules.room.api.dto.response;

import com.dienxoaychieu.chat.modules.room.domain.enums.RoomTypeEnum;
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
public class AdminRoomResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String name;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private RoomTypeEnum type;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String avatarUrl;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean isLocked;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String lockReason;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean requireApproval;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private long memberCount;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createdAt;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime updatedAt;
}
