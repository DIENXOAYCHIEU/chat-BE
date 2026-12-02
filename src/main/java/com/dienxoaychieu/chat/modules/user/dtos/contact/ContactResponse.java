package com.dienxoaychieu.chat.modules.user.dtos.contact;

import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ContactResponse {

    private Long id;
    private Long contactUserId;
    private String username;
    private String nickname;
    private String phone;
    private LocalDateTime lastActiveAt;
    private String avatar;
    private boolean isFriend;
    private boolean isFavorite;
    private boolean isBlocked;
    private LocalDateTime lastMessageAt;
    private LocalDateTime createdAt;
}
