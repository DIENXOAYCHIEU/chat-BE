package com.dienxoaychieu.chat.modules.user.dtos.room;

import com.dienxoaychieu.chat.common.enums.MemberStatusEnum;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomInvitePreviewResponse {

    private String code;
    private Long roomId;
    private String roomName;
    private String avatarUrl;
    private long memberCount;
    private boolean requireApproval;
    private MemberStatusEnum currentUserStatus;
}
