package com.dienxoaychieu.chat.modules.message.api.dto.request;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageForwardRequest {

    @NotEmpty(message = "Vui lòng chọn ít nhất một phòng đích để chuyển tiếp")
    private List<Long> targetRoomIds;
}
