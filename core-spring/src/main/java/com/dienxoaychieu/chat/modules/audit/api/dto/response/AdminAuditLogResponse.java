package com.dienxoaychieu.chat.modules.audit.api.dto.response;

import com.dienxoaychieu.chat.modules.audit.domain.enums.AuditActionEnum;
import com.dienxoaychieu.chat.modules.user.domain.enums.RoleEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminAuditLogResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private Long id;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private Long actorId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String actorUsername;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private RoleEnum actorRole;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private AuditActionEnum action;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String targetType;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private Long targetId;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String reason;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String details;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED, nullable = true)
    private String ipAddress;

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private LocalDateTime createdAt;
}
