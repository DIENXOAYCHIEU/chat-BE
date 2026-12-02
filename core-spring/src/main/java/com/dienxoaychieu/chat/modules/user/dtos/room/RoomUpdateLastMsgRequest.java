package com.dienxoaychieu.chat.modules.user.dtos.room;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomUpdateLastMsgRequest {

    @NotNull(message = "ID phòng không được để trống")
    private Long roomId;

    @NotNull(message = "ID tin nhắn cuối không được để trống")
    private Long lastMessageId;
}
