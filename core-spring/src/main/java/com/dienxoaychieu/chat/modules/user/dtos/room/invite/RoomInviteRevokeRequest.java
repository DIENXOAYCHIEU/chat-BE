package com.dienxoaychieu.chat.modules.user.dtos.room.invite;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomInviteRevokeRequest {

    @NotNull(message = "ID phòng không được để trống")
    private Long roomId;

    @NotNull(message = "ID mã mời không được để trống")
    private Long inviteId;
}
