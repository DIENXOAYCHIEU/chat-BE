package com.dienxoaychieu.chat.modules.room.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomUpdateIsMutedRequest {

    @NotNull(message = "ID phòng không được để trống")
    private Long roomId;

    @NotNull(message = "ID thành viên bị khóa không được để trống")
    private Long targetUserId;

    @NotNull(message = "Trạng thái khóa nhắn tin không được để trống")
    private Boolean isMuted;

    @Schema(nullable = true)
    private LocalDateTime mutedUntil;
}
