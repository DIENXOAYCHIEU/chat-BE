package com.dienxoaychieu.chat.modules.moderation.api.dto.response;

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
public class BannedWordResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String keyword;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private ViolationCategoryEnum category;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean autoBlock;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String createdByUsername;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createdAt;
}
