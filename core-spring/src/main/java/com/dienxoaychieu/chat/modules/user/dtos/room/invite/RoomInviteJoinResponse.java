package com.dienxoaychieu.chat.modules.user.dtos.room.invite;

import com.dienxoaychieu.chat.core.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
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
