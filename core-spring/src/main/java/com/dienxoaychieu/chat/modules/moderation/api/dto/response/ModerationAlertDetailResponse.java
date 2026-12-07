package com.dienxoaychieu.chat.modules.moderation.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ModerationAlertDetailResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private ModerationAlertResponse alert;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private long offenderPriorViolations;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String adminNote;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private List<AdminModerationMessageResponse> surroundingMessages;
}
