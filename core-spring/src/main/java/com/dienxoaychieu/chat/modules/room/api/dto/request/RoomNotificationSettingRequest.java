package com.dienxoaychieu.chat.modules.room.api.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomNotificationSettingRequest {

    @JsonIgnore
    private Long roomId;

    @NotNull(message = "Trạng thái tắt thông báo không được để trống")
    private Boolean muted;

    @Schema(nullable = true)
    private LocalDateTime mutedUntil;
}
