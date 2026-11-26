package com.dienxoaychieu.chat.dtos.message;

import com.dienxoaychieu.chat.common.enums.MessageTypeEnum;
import jakarta.validation.constraints.NotNull;
import lombok.*;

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
    private String fileUrl;
    private Long replyToId;
}