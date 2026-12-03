package com.dienxoaychieu.chat.modules.admin.dtos.user;

import com.dienxoaychieu.chat.common.enums.RoleEnum;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AdminUserDetailResponse {
    private Long id;
    private String username;
    private String name;
    private String email;
    private String bio;
    private String avatarUrl;
    private String backgroundUrl;
    private RoleEnum role;
    private boolean isVerified;
    private boolean isLocked;
    private LocalDateTime lockedUntil;
    private String lockReason;
    private boolean isDeleted;
    private LocalDateTime deletedAt;
    private long totalRoomsJoined;
    private long totalMessagesSent;
    private long violationCount;
    private LocalDateTime lastActiveAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
