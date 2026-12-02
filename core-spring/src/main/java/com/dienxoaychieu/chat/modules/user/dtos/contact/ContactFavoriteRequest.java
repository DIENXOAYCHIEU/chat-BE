package com.dienxoaychieu.chat.modules.user.dtos.contact;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContactFavoriteRequest {
    @NotNull(message = "ID người liên hệ không được để trống")
    private Long targetUserId;

    @NotNull(message = "Trạng thái yêu thích không được để trống")
    private Boolean isFavorite;
}
