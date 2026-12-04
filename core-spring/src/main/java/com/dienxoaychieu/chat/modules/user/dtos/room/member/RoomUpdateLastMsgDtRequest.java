package com.dienxoaychieu.chat.modules.user.dtos.room.member;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoomUpdateLastMsgDtRequest {

    @NotNull(message = "ID phòng không được để trống")
    private Long roomId;

    @NotNull(message = "ID người dùng không được để trống")
    private Long userId;

    @NotNull(message = "ID tin nhắn đã đọc không được để trống")
    private Long lastReadMessageId;
}
