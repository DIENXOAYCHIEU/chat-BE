package com.dienxoaychieu.chat.modules.room.api.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomReadReceiptRequest {

    @NotNull(message = "ID tin nhắn đã đọc không được để trống")
    private Long lastReadMessageId;
}
