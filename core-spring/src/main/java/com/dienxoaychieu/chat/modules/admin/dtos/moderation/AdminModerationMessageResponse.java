package com.dienxoaychieu.chat.modules.admin.dtos.moderation;

import com.dienxoaychieu.chat.common.enums.MessageTypeEnum;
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
public class AdminModerationMessageResponse {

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
