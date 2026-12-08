package com.dienxoaychieu.chat.modules.moderation.event;

// Sự kiện phát cảnh cáo chính thức tới người dùng từ module kiểm duyệt
public record AdminWarningNotificationEvent(
        Long adminId,
        Long offenderId,
        String offenderUsername,
        String title,
        String content
) {
}
