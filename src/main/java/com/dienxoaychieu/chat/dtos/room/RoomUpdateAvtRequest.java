package com.dienxoaychieu.chat.dtos.room;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomUpdateAvtRequest {

    @NotNull(message = "ID phòng không được để trống")
    private Long roomId;

    @NotBlank(message = "Đường dẫn ảnh đại diện không được để trống")
    private String avatarUrl;
}
