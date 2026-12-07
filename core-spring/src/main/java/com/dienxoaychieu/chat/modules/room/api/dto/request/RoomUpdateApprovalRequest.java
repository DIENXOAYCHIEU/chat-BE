package com.dienxoaychieu.chat.modules.room.api.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomUpdateApprovalRequest {

    @NotNull(message = "ID phòng không được để trống")
    private Long roomId;

    @NotNull(message = "Trạng thái yêu cầu duyệt không được để trống")
    private Boolean requireApproval;
}
