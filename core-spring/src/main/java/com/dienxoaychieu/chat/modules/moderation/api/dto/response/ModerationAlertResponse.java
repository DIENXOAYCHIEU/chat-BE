package com.dienxoaychieu.chat.modules.moderation.api.dto.response;

import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationActionEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ViolationCategoryEnum;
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
public class ModerationAlertResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private ModerationTargetTypeEnum targetType;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long targetId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long offenderUserId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String offenderUsername;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private Long roomId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String roomName;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private ViolationCategoryEnum category;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private Double aiConfidenceScore;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String aiSummary;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String flaggedContent;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private ModerationStatusEnum status;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private ModerationActionEnum actionTaken;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private Long reviewedByAdminId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private Long reportedByUserId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String reportedByUsername;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String reportReason;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private LocalDateTime reviewedAt;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createdAt;
}
