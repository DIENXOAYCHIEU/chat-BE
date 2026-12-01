package com.dienxoaychieu.chat.common.enums;

public enum ViolationCategoryEnum {
    SPAM("Tin rác / Quảng cáo"),
    HATE_SPEECH("Ngôn từ thù ghét / Xúc phạm"),
    NSFW("Nội dung nhạy cảm / 18+"),
    VIOLENCE("Bạo lực / Đe dọa"),
    SCAM("Lừa đảo / Giả mạo"),
    BANNED_KEYWORD("Chứa từ khóa cấm"),
    OTHER("Vi phạm khác");

    private final String description;

    ViolationCategoryEnum(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return this.description;
    }
}