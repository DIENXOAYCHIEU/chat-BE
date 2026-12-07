package com.dienxoaychieu.chat.modules.room.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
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

    @Schema(nullable = true)
    private LocalDateTime expiresAt;

    @Min(value = 1, message = "Số lượt sử dụng tối đa phải lớn hơn hoặc bằng 1")
    @Schema(nullable = true)
    private Integer maxUses;
}
