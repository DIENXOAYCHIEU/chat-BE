package com.dienxoaychieu.chat.modules.message.api.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MessageReactionRequest {

    @NotBlank(message = "Emoji không được để trống")
    @Size(max = 32, message = "Emoji tối đa 32 ký tự")
    private String emoji;
}
