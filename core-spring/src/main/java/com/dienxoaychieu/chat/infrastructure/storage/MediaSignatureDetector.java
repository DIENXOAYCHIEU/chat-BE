package com.dienxoaychieu.chat.infrastructure.storage;

import static com.dienxoaychieu.chat.infrastructure.storage.ByteSignatureMatcher.matchesAt;
import static com.dienxoaychieu.chat.infrastructure.storage.ByteSignatureMatcher.startsWith;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class MediaSignatureDetector {

    public String detectMedia(byte[] b, String originalFilename, String declaredType) {
        String imageMime = detectImage(b);
        if (imageMime != null) {
            return imageMime;
        }
        return detectAudioOrVideo(b, originalFilename, declaredType);
    }

    public String detectImage(byte[] b) {
        if (startsWith(b, 0xFF, 0xD8, 0xFF)) {
            return "image/jpeg";
        }
        if (startsWith(b, 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A)) {
            return "image/png";
        }
        if (startsWith(b, 0x47, 0x49, 0x46, 0x38)) {
            return "image/gif";
        }
        if (b.length >= 12
                && startsWith(b, 0x52, 0x49, 0x46, 0x46)
                && matchesAt(b, 8, 0x57, 0x45, 0x42, 0x50)) {
            return "image/webp";
        }
        if (b.length >= 12 && matchesAt(b, 4, 0x66, 0x74, 0x79, 0x70)) {
            String brand = new String(b, 8, 4, StandardCharsets.US_ASCII);
            if (brand.equals("heic") || brand.equals("heix") || brand.equals("hevc") || brand.equals("mif1")) {
                return "image/heic";
            }
        }
        return null;
    }

    public String detectAudioOrVideo(byte[] b, String originalFilename, String declaredType) {
        if (b.length >= 12 && matchesAt(b, 4, 0x66, 0x74, 0x79, 0x70)) {
            String brand = new String(b, 8, 4, StandardCharsets.US_ASCII);
            if (brand.startsWith("M4A") || brand.startsWith("M4B")) {
                return "audio/mp4";
            }
            if (brand.equals("qt  ")) {
                return "video/quicktime";
            }
            return "video/mp4";
        }
        if (startsWith(b, 0x1A, 0x45, 0xDF, 0xA3)) {
            return isAudioWebm(originalFilename, declaredType) ? "audio/webm" : "video/webm";
        }
        if (b.length >= 12 && startsWith(b, 0x52, 0x49, 0x46, 0x46)) {
            if (matchesAt(b, 8, 0x41, 0x56, 0x49, 0x20)) {
                return "video/x-msvideo";
            }
            if (matchesAt(b, 8, 0x57, 0x41, 0x56, 0x45)) {
                return "audio/wav";
            }
        }
        if (startsWith(b, 0x49, 0x44, 0x33)
                || startsWith(b, 0xFF, 0xFB)
                || startsWith(b, 0xFF, 0xF3)
                || startsWith(b, 0xFF, 0xF2)) {
            return "audio/mpeg";
        }
        if (startsWith(b, 0xFF, 0xF1) || startsWith(b, 0xFF, 0xF9)) {
            return "audio/aac";
        }
        if (startsWith(b, 0x4F, 0x67, 0x67, 0x53)) {
            return "audio/ogg";
        }
        if (startsWith(b, 0x66, 0x4C, 0x61, 0x43)) {
            return "audio/flac";
        }
        return null;
    }

    private boolean isAudioWebm(String filename, String declaredType) {
        if (declaredType != null && declaredType.toLowerCase(Locale.ROOT).startsWith("audio/")) {
            return true;
        }
        String lower = filename != null ? filename.toLowerCase(Locale.ROOT) : "";
        return lower.endsWith(".weba") || lower.endsWith(".opus");
    }
}
