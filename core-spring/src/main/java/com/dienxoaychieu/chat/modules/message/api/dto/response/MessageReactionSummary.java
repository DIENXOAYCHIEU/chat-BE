package com.dienxoaychieu.chat.modules.message.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.ArrayList;
import java.util.List;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageReactionSummary {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String emoji;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private long count;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean reactedByCurrentUser;

    @Builder.Default
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private List<ReactionUserDto> users = new ArrayList<>();

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ReactionUserDto {
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        private Long userId;

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        private String username;

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        private String name;

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
        private String avatar;
    }
}
