package com.dienxoaychieu.chat.modules.admin.dtos.audit;

import com.dienxoaychieu.chat.core.enums.AuditActionEnum;
import com.dienxoaychieu.chat.core.enums.RoleEnum;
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

    private Long id;
    private Long actorId;
    private String actorUsername;
    private RoleEnum actorRole;
    private AuditActionEnum action;
    private String targetType;
    private Long targetId;
    private String reason;
    private String details;
    private String ipAddress;
    private LocalDateTime createdAt;
}
