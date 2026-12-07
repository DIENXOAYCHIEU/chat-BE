package com.dienxoaychieu.chat.modules.room.api.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomUpdateAvtRequest {

    @NotNull(message = "ID phòng không được để trống")
    private Long roomId;

    @NotNull(message = "Ảnh đại diện không được để trống")
    private MultipartFile file;
}
