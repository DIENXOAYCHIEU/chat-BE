package com.dienxoaychieu.chat.modules.user.dtos.message;

import com.dienxoaychieu.chat.common.enums.MessageTypeEnum;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageResponse {

    private Long id;
    private Long roomId;
    private Long senderId;
    private String senderName;
    private String senderAvatar;
    private MessageTypeEnum type;
    private String content;
    private String fileUrl;
    private Long replyToId;
    private String replyToContent;
    private Boolean isDeleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
