package com.dienxoaychieu.chat.modules.admin.dtos.user;

import com.dienxoaychieu.chat.common.enums.RoleEnum;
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