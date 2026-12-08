package com.dienxoaychieu.chat.modules.moderation.api.dto.request;

import com.dienxoaychieu.chat.modules.moderation.domain.enums.ViolationCategoryEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class BannedWordCreateRequest {

    @NotBlank(message = "Từ khóa cấm không được để trống")
    @Size(max = 100, message = "Từ khóa cấm tối đa 100 ký tự")
    private String keyword;

    @NotNull(message = "Danh mục vi phạm không được để trống")
    private ViolationCategoryEnum category;

    // true: chặn gửi tin nhắn ngay lập tức; false: cho gửi nhưng đẩy cảnh báo cho AI/Admin
    private boolean autoBlock = true;
}
