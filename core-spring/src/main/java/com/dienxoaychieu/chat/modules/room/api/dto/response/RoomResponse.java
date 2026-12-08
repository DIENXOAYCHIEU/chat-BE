package com.dienxoaychieu.chat.modules.room.api.dto.response;

import com.dienxoaychieu.chat.modules.message.api.dto.response.MessageResponse;
import com.dienxoaychieu.chat.modules.room.domain.enums.RoomTypeEnum;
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
public class RoomResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String name;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private RoomTypeEnum type;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String avatarUrl;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String bgUrl;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private MessageResponse lastMessage;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private Long lastReadMessageId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long unreadCount;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean isMuted;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private LocalDateTime mutedUntil;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean notificationsMuted;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private LocalDateTime notificationsMutedUntil;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean isLocked;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String lockReason;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Boolean requireApproval;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createdAt;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime updatedAt;

    @Builder.Default
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private List<RoomMemberResponse> members = new ArrayList<>();
}
