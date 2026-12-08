package com.dienxoaychieu.chat.common.constants;

import java.time.format.DateTimeFormatter;
import java.util.Set;

public final class AppConstants {

    public static final String SYSTEM_SENDER_NAME = "Hệ thống";
    public static final DateTimeFormatter LOCK_TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

    public static final long MAX_IMAGE_FILE_SIZE = 5L * 1024 * 1024;
    public static final long MAX_MESSAGE_IMAGE_SIZE = 10L * 1024 * 1024;
    public static final long MAX_MESSAGE_AUDIO_SIZE = 15L * 1024 * 1024;
    public static final long MAX_MESSAGE_FILE_SIZE = 20L * 1024 * 1024;
    public static final long MAX_MESSAGE_VIDEO_SIZE = 25L * 1024 * 1024;

    public static final long MESSAGE_EDIT_TIME_LIMIT_MINUTES = 15L;

    public static final Set<String> ALLOWED_IMAGE_CONTENT_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp"
    );

    public static final Set<String> ALLOWED_MESSAGE_IMAGE_TYPES = Set.of(
            "image/jpeg",
            "image/png",
            "image/webp",
            "image/gif"
    );

    public static final Set<String> ALLOWED_MESSAGE_VIDEO_TYPES = Set.of(
            "video/mp4",
            "video/webm",
            "video/quicktime",
            "video/x-msvideo"
    );

    public static final Set<String> ALLOWED_MESSAGE_AUDIO_TYPES = Set.of(
            "audio/mpeg",
            "audio/wav",
            "audio/ogg",
            "audio/mp4",
            "audio/aac",
            "audio/flac",
            "audio/webm"
    );

    public static final Set<String> ALLOWED_MESSAGE_DOCUMENT_TYPES = Set.of(
            "application/pdf",
            "application/zip",
            "application/x-rar-compressed",
            "application/x-7z-compressed",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/vnd.ms-powerpoint",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation",
            "text/plain",
            "text/csv",
            "application/json"
    );

    private AppConstants() {
    }
}
