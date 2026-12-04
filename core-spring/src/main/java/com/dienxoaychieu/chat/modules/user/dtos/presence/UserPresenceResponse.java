package com.dienxoaychieu.chat.modules.user.dtos.presence;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserPresenceResponse {

    private Long userId;
    private String username;
    private String name;
    private String avatar;
    private boolean isOnline;
    private LocalDateTime lastSeen;
}
