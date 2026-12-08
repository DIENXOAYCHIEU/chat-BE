package com.dienxoaychieu.chat.modules.user.api.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContactBlockRequest {
    @NotNull(message = "ID người liên hệ không được để trống")
    private Long targetUserId;

    @NotNull(message = "Trạng thái chặn không được để trống")
    private Boolean isBlocked;
}
