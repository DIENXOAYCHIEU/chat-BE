package com.dienxoaychieu.chat.modules.moderation.api.dto.response;

import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ViolationCategoryEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private ModerationTargetTypeEnum targetType;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long targetId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private ViolationCategoryEnum category;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String reason;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private ModerationStatusEnum status;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createdAt;
}
