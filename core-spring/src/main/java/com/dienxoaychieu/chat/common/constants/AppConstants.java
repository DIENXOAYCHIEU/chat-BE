package com.dienxoaychieu.chat.common.constants;

import java.time.format.DateTimeFormatter;
import java.util.Set;

public final class AppConstants {

    public static final String SYSTEM_SENDER_NAME = "Hệ thống";
    public static final DateTimeFormatter LOCK_TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

    public static final long MAX_IMAGE_FILE_SIZE = 5L * 1024 * 1024;
    public static final Set<String> ALLOWED_IMAGE_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    private AppConstants() {
    }
}
