package com.dienxoaychieu.chat.modules.moderation.api.dto.response;

import com.dienxoaychieu.chat.modules.message.domain.enums.MessageTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminModerationMessageResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long roomId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private Long senderId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String senderName;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String senderAvatar;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private MessageTypeEnum type;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String content;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String fileUrl;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private Long replyToId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String replyToContent;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean isDeleted;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createdAt;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime updatedAt;
}
