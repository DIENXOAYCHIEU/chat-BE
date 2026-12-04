package com.dienxoaychieu.chat.modules.user.dtos.room.member;

import com.fasterxml.jackson.annotation.JsonIgnore;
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

    private LocalDateTime mutedUntil;
}
