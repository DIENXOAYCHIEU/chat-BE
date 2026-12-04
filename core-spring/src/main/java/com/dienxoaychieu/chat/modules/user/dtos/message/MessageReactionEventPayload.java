package com.dienxoaychieu.chat.modules.user.dtos.message;

import java.util.List;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageReactionEventPayload {

    private Long messageId;
    private Long roomId;
    private Long actorUserId;
    private String actorUsername;
    private String emoji;
    private String action; // ADDED hoặc REMOVED
    private List<MessageReactionSummary> reactions;
}
