package com.dienxoaychieu.chat.dtos.room;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomUpdateBgRequest {

    @NotNull(message = "ID phòng không được để trống")
    private Long roomId;

    @NotBlank(message = "Đường dẫn ảnh nền không được để trống")
    private String bgUrl;
}
