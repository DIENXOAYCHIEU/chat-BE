package com.dienxoaychieu.chat.modules.user.dtos.message;

import com.dienxoaychieu.chat.core.enums.MessageTypeEnum;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import lombok.*;
import org.springframework.web.multipart.MultipartFile;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageCreateRequest {

    @NotNull(message = "ID phòng không được để trống")
    private Long roomId;

    @Builder.Default
    private MessageTypeEnum type = MessageTypeEnum.TEXT;

    private String content;
    private MultipartFile fileUrl;
    private Long replyToId;
    private List<Long> mentionedUserIds;
}
