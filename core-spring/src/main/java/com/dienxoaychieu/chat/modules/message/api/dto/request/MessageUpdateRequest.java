package com.dienxoaychieu.chat.modules.message.api.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import java.util.List;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageUpdateRequest {

    @JsonIgnore
    private Long messageId;

    @NotBlank(message = "Nội dung tin nhắn không được để trống")
    private String content;

    private List<Long> mentionedUserIds;
}
