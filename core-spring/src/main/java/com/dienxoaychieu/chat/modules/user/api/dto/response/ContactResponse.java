package com.dienxoaychieu.chat.modules.user.api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContactResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long contactUserId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String username;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String name;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String email;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private LocalDateTime lastActiveAt;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean isOnline;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String avatar;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean isFriend;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean isFavorite;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private boolean isBlocked;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private LocalDateTime lastMessageAt;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createdAt;
}
