package com.dienxoaychieu.chat.modules.room.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomUpdateNameRequest {

    @NotNull(message = "ID phòng không được để trống")
    private Long roomId;

    @NotBlank(message = "Tên phòng không được để trống")
    private String name;
}
