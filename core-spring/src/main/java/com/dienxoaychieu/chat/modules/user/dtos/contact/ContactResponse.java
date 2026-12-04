package com.dienxoaychieu.chat.modules.user.dtos.contact;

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

    private Long id;
    private Long contactUserId;
    private String username;
    private String name;
    private String email;
    private LocalDateTime lastActiveAt;
    private boolean isOnline;
    private String avatar;
    private boolean isFriend;
    private boolean isFavorite;
    private boolean isBlocked;
    private LocalDateTime lastMessageAt;
    private LocalDateTime createdAt;
}
