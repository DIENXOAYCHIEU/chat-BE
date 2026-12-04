package com.dienxoaychieu.chat.modules.user.dtos.room;

import com.dienxoaychieu.chat.common.enums.MemberStatusEnum;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomInviteJoinResponse {

    private Long roomId;
    private String roomName;
    private String avatarUrl;
    private MemberStatusEnum status;
    private String message;
    private RoomResponse room;
}
