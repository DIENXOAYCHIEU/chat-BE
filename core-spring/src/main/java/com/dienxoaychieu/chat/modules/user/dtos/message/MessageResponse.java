package com.dienxoaychieu.chat.modules.user.dtos.message;

import com.dienxoaychieu.chat.core.enums.MessageTypeEnum;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import lombok.*;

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
    private String fileName;
    private Long fileSize;
    private String mimeType;
    private Long replyToId;
    private String replyToContent;
    private List<Long> mentionedUserIds;
    private Boolean isEdited;
    private LocalDateTime editedAt;
    private Boolean isForwarded;
    private Boolean isDeleted;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Builder.Default
    private List<MessageReactionSummary> reactions = new ArrayList<>();
}
