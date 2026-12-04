package com.dienxoaychieu.chat.modules.user.dtos.room.member;

import com.dienxoaychieu.chat.core.enums.MemberRoleEnum;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomUpdateRoleRequest {

    @NotNull(message = "ID phòng không được để trống")
    private Long roomId;

    @NotNull(message = "ID thành viên không được để trống")
    private Long targetUserId;

    @NotNull(message = "Vai trò mới không được để trống")
    private MemberRoleEnum role;
}
