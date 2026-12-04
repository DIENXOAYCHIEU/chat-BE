package com.dienxoaychieu.chat.modules.user.dtos.room.member;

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
