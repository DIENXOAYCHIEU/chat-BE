package com.dienxoaychieu.chat.infrastructure.storage;

import java.io.IOException;
import java.io.InputStream;
import org.springframework.web.multipart.MultipartFile;

public final class ByteSignatureMatcher {

    public static final int DEFAULT_HEADER_SIZE = 64;

    private ByteSignatureMatcher() {
    }

    public static byte[] readHeader(MultipartFile file) {
        return readHeader(file, DEFAULT_HEADER_SIZE);
    }

    public static byte[] readHeader(MultipartFile file, int maxBytes) {
        if (file == null || file.isEmpty() || maxBytes <= 0) {
            return new byte[0];
        }
        try (InputStream inputStream = file.getInputStream()) {
            byte[] buffer = new byte[maxBytes];
            int bytesRead = inputStream.read(buffer);
            if (bytesRead <= 0) {
                return new byte[0];
            }
            if (bytesRead == maxBytes) {
                return buffer;
            }
            byte[] trimmed = new byte[bytesRead];
            System.arraycopy(buffer, 0, trimmed, 0, bytesRead);
            return trimmed;
        } catch (IOException ex) {
            return new byte[0];
        }
    }

    public static boolean startsWith(byte[] data, int... prefix) {
        return matchesAt(data, 0, prefix);
    }

    public static boolean matchesAt(byte[] data, int offset, int... prefix) {
        if (data == null || data.length < offset + prefix.length) {
            return false;
        }
        for (int i = 0; i < prefix.length; i++) {
            if ((data[offset + i] & 0xFF) != prefix[i]) {
                return false;
            }
        }
        return true;
    }

    public static boolean isPlainText(byte[] bytes) {
        if (bytes == null || bytes.length == 0) {
            return false;
        }
        for (byte value : bytes) {
            int unsigned = value & 0xFF;
            if (unsigned == 0) {
                return false;
            }
            if (unsigned < 0x20 && unsigned != '\n' && unsigned != '\r' && unsigned != '\t') {
                return false;
            }
        }
        return true;
    }
}
