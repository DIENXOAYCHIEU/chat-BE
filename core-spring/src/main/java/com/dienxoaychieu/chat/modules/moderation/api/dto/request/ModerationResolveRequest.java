package com.dienxoaychieu.chat.modules.moderation.api.dto.request;

import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationActionEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationStatusEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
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
    @Schema(nullable = true)
    private LocalDateTime lockUntil;
}
