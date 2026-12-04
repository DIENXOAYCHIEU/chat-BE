package com.dienxoaychieu.chat.modules.user.dtos.room;

import com.dienxoaychieu.chat.core.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.member.RoomMemberResponse;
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

    private Long id;
    private String name;
    private RoomTypeEnum type;
    private String avatarUrl;
    private String bgUrl;
    private MessageResponse lastMessage;
    private Long lastReadMessageId;
    private Long unreadCount;
    private Boolean isMuted;
    private LocalDateTime mutedUntil;
    private Boolean notificationsMuted;
    private LocalDateTime notificationsMutedUntil;
    private Boolean isLocked;
    private String lockReason;
    private Boolean requireApproval;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Builder.Default
    private List<RoomMemberResponse> members = new ArrayList<>();
}
