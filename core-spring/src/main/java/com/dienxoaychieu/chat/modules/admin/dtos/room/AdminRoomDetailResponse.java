package com.dienxoaychieu.chat.modules.admin.dtos.room;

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

    private AdminRoomResponse room;
    private long totalMessages;
    private long pendingAlertsCount;
    private List<AdminRoomMemberResponse> members;
}
