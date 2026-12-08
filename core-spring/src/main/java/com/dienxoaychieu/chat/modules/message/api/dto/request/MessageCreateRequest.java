package com.dienxoaychieu.chat.modules.message.api.dto.request;

import com.dienxoaychieu.chat.modules.message.domain.enums.MessageTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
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

    @Schema(nullable = true)
    private String content;

    private MultipartFile fileUrl;

    @Schema(nullable = true)
    private String clientMessageId;

    @Schema(nullable = true)
    private Long replyToId;
    private List<Long> mentionedUserIds;
}
