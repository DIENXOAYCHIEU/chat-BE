package com.dienxoaychieu.chat.modules.user.dtos.room;

import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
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

    private String name;

    @NotNull(message = "Loại phòng không được để trống")
    private RoomTypeEnum type;

    private String avatarUrl;

    private String bgUrl;

    private Boolean requireApproval;

    @Builder.Default
    private List<Long> memberIds = new ArrayList<>();
}
