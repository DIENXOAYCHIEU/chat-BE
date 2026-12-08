package com.dienxoaychieu.chat.modules.message.api.dto.response;

import com.dienxoaychieu.chat.modules.message.domain.enums.MessageTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageResponse {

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
    private String fileName;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private Long fileSize;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String mimeType;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private Long replyToId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String replyToContent;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private List<Long> mentionedUserIds;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean isEdited;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private LocalDateTime editedAt;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean isForwarded;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean isDeleted;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createdAt;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime updatedAt;

    @Builder.Default
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private List<MessageReactionSummary> reactions = new ArrayList<>();
}
