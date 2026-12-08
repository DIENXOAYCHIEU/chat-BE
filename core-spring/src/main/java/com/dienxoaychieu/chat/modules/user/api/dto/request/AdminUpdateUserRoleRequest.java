package com.dienxoaychieu.chat.modules.user.api.dto.request;

import com.dienxoaychieu.chat.modules.user.domain.enums.RoleEnum;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AdminUpdateUserRoleRequest {

    @JsonIgnore
    private Long userId;

    @NotNull(message = "Vai trò mới không được để trống")
    private RoleEnum role;
}
