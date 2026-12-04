package com.dienxoaychieu.chat.modules.user.dtos.room.pin;

import com.dienxoaychieu.chat.modules.user.dtos.message.MessageResponse;
import java.time.LocalDateTime;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PinnedMessageResponse {

    private Long id;
    private Long roomId;
    private MessageResponse message;
    private Long pinnedByUserId;
    private String pinnedByName;
    private LocalDateTime pinnedAt;
}
