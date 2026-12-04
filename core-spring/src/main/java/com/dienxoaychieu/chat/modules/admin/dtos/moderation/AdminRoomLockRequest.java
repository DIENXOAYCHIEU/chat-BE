package com.dienxoaychieu.chat.modules.admin.dtos.moderation;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class AdminRoomLockRequest {

    @JsonIgnore
    private Long roomId;

    @NotNull(message = "Trạng thái khóa phòng không được để trống")
    private Boolean isLocked;

    @Size(max = 500, message = "Lý do khóa phòng tối đa 500 ký tự")
    private String reason;
}
