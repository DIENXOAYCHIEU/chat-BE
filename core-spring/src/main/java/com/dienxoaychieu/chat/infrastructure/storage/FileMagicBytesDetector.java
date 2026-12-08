package com.dienxoaychieu.chat.infrastructure.storage;

import static com.dienxoaychieu.chat.infrastructure.storage.ByteSignatureMatcher.startsWith;

import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
@RequiredArgsConstructor
public class FileMagicBytesDetector {

    private final FileSecurityScanner securityScanner;
    private final MediaSignatureDetector mediaDetector;

    public String detectMimeType(MultipartFile file) {
        byte[] header = ByteSignatureMatcher.readHeader(file);
        if (header.length == 0) {
            return null;
        }

        String originalFilename = file.getOriginalFilename();
        if (securityScanner.isDangerousFile(header, originalFilename)) {
            return "application/x-executable";
        }

        String mediaMime = mediaDetector.detectMedia(header, originalFilename, file.getContentType());
        if (mediaMime != null) {
            return mediaMime;
        }

        return detectDocument(header, originalFilename, file.getContentType());
    }

    public String detectDocument(byte[] b, String originalFilename, String declaredType) {
        if (startsWith(b, 0x25, 0x50, 0x44, 0x46)) {
            return "application/pdf";
        }
        if (startsWith(b, 0x52, 0x61, 0x72, 0x21)) {
            return "application/x-rar-compressed";
        }
        if (startsWith(b, 0x37, 0x7A, 0xBC, 0xAF, 0x27, 0x1C)) {
            return "application/x-7z-compressed";
        }
        if (startsWith(b, 0xD0, 0xCF, 0x11, 0xE0, 0xA1, 0xB1, 0x1A, 0xE1)) {
            return resolveLegacyOfficeMime(originalFilename);
        }
        if (startsWith(b, 0x50, 0x4B, 0x03, 0x04)) {
            return resolveZipOrOpenXmlMime(originalFilename);
        }
        if (ByteSignatureMatcher.isPlainText(b)) {
            return resolveTextMime(originalFilename, declaredType);
        }
        return null;
    }

    private String resolveLegacyOfficeMime(String filename) {
        String lower = filename != null ? filename.toLowerCase(Locale.ROOT) : "";
        if (lower.endsWith(".xls")) {
            return "application/vnd.ms-excel";
        }
        if (lower.endsWith(".ppt")) {
            return "application/vnd.ms-powerpoint";
        }
        return "application/msword";
    }

    private String resolveZipOrOpenXmlMime(String filename) {
        String lower = filename != null ? filename.toLowerCase(Locale.ROOT) : "";
        if (lower.endsWith(".docx")) {
            return "application/vnd.openxmlformats-officedocument.wordprocessingml.document";
        }
        if (lower.endsWith(".xlsx")) {
            return "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";
        }
        if (lower.endsWith(".pptx")) {
            return "application/vnd.openxmlformats-officedocument.presentationml.presentation";
        }
        return "application/zip";
    }

    private String resolveTextMime(String filename, String declaredType) {
        String lower = filename != null ? filename.toLowerCase(Locale.ROOT) : "";
        if (lower.endsWith(".csv")) {
            return "text/csv";
        }
        if (lower.endsWith(".json") || "application/json".equalsIgnoreCase(declaredType)) {
            return "application/json";
        }
        return "text/plain";
    }
}
