package com.dienxoaychieu.chat.dtos.room;

import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomResponse {

    private Long id;
    private String name;
    private RoomTypeEnum type;
    private String avatarUrl;
    private String bgUrl;
    private Long lastReadMessageId;
    private Long unreadCount;
    private Boolean isMuted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<RoomMemberResponse> members;
}
