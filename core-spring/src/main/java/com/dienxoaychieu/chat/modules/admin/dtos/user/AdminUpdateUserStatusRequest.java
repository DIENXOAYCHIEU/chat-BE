package com.dienxoaychieu.chat.modules.admin.dtos.user;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AdminUpdateUserStatusRequest {

    @JsonIgnore
    private Long userId;

    @NotNull(message = "Trạng thái khóa không được để trống")
    private Boolean isLocked;

    @Size(max = 500, message = "Lý do khóa tối đa 500 ký tự")
    private String lockReason;

    // Null nếu khóa vĩnh viễn cho tới khi Admin mở lại
    private LocalDateTime lockedUntil;
}
