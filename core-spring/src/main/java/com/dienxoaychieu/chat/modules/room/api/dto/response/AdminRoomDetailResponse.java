package com.dienxoaychieu.chat.modules.room.api.dto.response;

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
public class AdminRoomDetailResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private AdminRoomResponse room;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private long totalMessages;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private long pendingAlertsCount;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private List<AdminRoomMemberResponse> members;
}
