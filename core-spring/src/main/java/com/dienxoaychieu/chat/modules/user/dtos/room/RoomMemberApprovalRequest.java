package com.dienxoaychieu.chat.modules.user.dtos.room;

import com.dienxoaychieu.chat.common.enums.MemberStatusEnum;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomMemberApprovalRequest {

    @NotNull(message = "ID phòng không được để trống")
    private Long roomId;

    @NotNull(message = "ID người dùng cần duyệt không được để trống")
    private Long targetUserId;

    @NotNull(message = "Trạng thái duyệt không được để trống")
    private MemberStatusEnum status;
}
