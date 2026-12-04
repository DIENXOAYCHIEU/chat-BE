package com.dienxoaychieu.chat.modules.admin.dtos.room;

import com.dienxoaychieu.chat.core.enums.RoomTypeEnum;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminRoomResponse {

    private Long id;
    private String name;
    private RoomTypeEnum type;
    private String avatarUrl;
    private boolean isLocked;
    private String lockReason;
    private boolean requireApproval;
    private long memberCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
