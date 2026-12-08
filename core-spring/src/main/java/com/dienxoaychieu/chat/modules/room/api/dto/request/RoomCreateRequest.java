package com.dienxoaychieu.chat.modules.room.api.dto.request;

import com.dienxoaychieu.chat.modules.room.domain.enums.RoomTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomCreateRequest {

    @Schema(nullable = true)
    private String name;

    @NotNull(message = "Loại phòng không được để trống")
    private RoomTypeEnum type;

    @Schema(nullable = true)
    private String avatarUrl;

    @Schema(nullable = true)
    private String bgUrl;

    private Boolean requireApproval;

    @Builder.Default
    private List<Long> memberIds = new ArrayList<>();
}
