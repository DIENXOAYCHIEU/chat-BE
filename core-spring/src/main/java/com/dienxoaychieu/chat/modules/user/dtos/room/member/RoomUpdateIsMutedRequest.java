package com.dienxoaychieu.chat.modules.user.dtos.room.member;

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

    private LocalDateTime mutedUntil;
}
