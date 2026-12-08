package com.dienxoaychieu.chat.modules.user.api.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContactCreateRequest {

    @NotBlank(message = "Email người liên hệ không được để trống")
    @Email(message = "Email không đúng định dạng")
    private String email;
}
