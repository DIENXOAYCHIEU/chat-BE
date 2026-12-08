package com.dienxoaychieu.chat.modules.message.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageReactionEventPayload {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long messageId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long roomId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long actorUserId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String actorUsername;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String emoji;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, allowableValues = {"ADDED", "REMOVED"})
    private String action; // ADDED hoặc REMOVED

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private List<MessageReactionSummary> reactions;
}
