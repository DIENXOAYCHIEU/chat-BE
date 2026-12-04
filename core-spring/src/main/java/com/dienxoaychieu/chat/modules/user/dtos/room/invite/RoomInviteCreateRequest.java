package com.dienxoaychieu.chat.modules.user.dtos.room.invite;

import jakarta.validation.constraints.Min;
import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomInviteCreateRequest {

    private Long roomId;

    private LocalDateTime expiresAt;

    @Min(value = 1, message = "Số lượt sử dụng tối đa phải lớn hơn hoặc bằng 1")
    private Integer maxUses;
}
