package com.dienxoaychieu.chat.modules.user.dtos.room;

import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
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
    private MessageResponse lastMessage;
    private Long lastReadMessageId;
    private Long unreadCount;
    private Boolean isMuted;
    private LocalDateTime mutedUntil;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Builder.Default
    private List<RoomMemberResponse> members = new ArrayList<>();
}
