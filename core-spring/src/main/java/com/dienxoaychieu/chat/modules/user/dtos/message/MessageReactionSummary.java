package com.dienxoaychieu.chat.modules.user.dtos.message;

import java.util.ArrayList;
import java.util.List;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageReactionSummary {

    private String emoji;
    private long count;
    private boolean reactedByCurrentUser;

    @Builder.Default
    private List<ReactionUserDto> users = new ArrayList<>();

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ReactionUserDto {
        private Long userId;
        private String username;
        private String name;
        private String avatar;
    }
}
