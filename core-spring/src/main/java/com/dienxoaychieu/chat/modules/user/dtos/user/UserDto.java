package com.dienxoaychieu.chat.modules.user.dtos.user;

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
public class UserDto {

    private Long id;
    private String username;
    private String email;
    private String avatar;
    private String bgUrl;
    private String name;
    private String bio;
    private LocalDateTime lastActiveAt;
    private RoleEnum role;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}
