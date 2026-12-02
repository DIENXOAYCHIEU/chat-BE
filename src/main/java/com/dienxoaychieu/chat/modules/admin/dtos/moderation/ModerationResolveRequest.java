package com.dienxoaychieu.chat.modules.admin.dtos.moderation;

import com.dienxoaychieu.chat.common.enums.ModerationActionEnum;
import com.dienxoaychieu.chat.common.enums.ModerationStatusEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class ModerationResolveRequest {

    @JsonIgnore
    private Long alertId;

    @NotNull(message = "Trạng thái xử lý không được để trống")
    private ModerationStatusEnum status; // CONFIRMED hoặc DISMISSED

    @NotNull(message = "Hành động xử lý không được để trống")
    private ModerationActionEnum action;

    @Size(max = 500, message = "Ghi chú xử lý tối đa 500 ký tự")
    private String adminNote;

    // Dùng khi action == LOCK_USER (null = khóa vĩnh viễn)
    private LocalDateTime lockUntil;
}