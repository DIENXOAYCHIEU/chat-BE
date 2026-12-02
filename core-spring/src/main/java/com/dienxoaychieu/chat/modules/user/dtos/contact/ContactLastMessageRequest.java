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
public class ContactLastMessageRequest {
    private Long ownerId;
    private Long targetUserId;
    private LocalDateTime lastMessageAt;
}
