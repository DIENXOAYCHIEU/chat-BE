package com.dienxoaychieu.chat.modules.room.api.dto.response;

import com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomInviteJoinResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long roomId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String roomName;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String avatarUrl;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private MemberStatusEnum status;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String message;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private RoomResponse room;
}
