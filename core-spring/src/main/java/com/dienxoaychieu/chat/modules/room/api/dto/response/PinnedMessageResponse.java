package com.dienxoaychieu.chat.modules.room.api.dto.response;

import com.dienxoaychieu.chat.modules.message.api.dto.response.MessageResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PinnedMessageResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long roomId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private MessageResponse message;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private Long pinnedByUserId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String pinnedByName;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime pinnedAt;
}
