package com.dienxoaychieu.chat.modules.auth.api.dto.response;

import com.dienxoaychieu.chat.modules.user.api.dto.response.UserDto;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String accessToken;

    @Builder.Default
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String type = "Bearer";

    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private UserDto user;

    public LoginResponse(String accessToken, UserDto user) {
        this.accessToken = accessToken;
        this.user = user;
    }
}
