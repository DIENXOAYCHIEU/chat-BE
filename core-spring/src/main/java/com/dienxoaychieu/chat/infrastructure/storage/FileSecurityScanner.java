package com.dienxoaychieu.chat.infrastructure.storage;

import static com.dienxoaychieu.chat.infrastructure.storage.ByteSignatureMatcher.startsWith;

import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component
public class FileSecurityScanner {

    private static final Set<String> DANGEROUS_EXTENSIONS = Set.of(
            ".exe", ".dll", ".bat", ".cmd", ".ps1", ".vbs", ".sh",
            ".html", ".htm", ".svg", ".xml", ".js", ".mjs", ".php", ".jsp"
    );

    public boolean isDangerousFile(MultipartFile file) {
        byte[] header = ByteSignatureMatcher.readHeader(file);
        if (header.length == 0) {
            return true;
        }
        return isDangerousFile(header, file.getOriginalFilename());
    }

    public boolean isDangerousFile(byte[] header, String originalFilename) {
        return isDangerousExecutable(header) || isDangerousWebOrScript(header, originalFilename);
    }

    public boolean isDangerousExecutable(byte[] b) {
        if (startsWith(b, 0x4D, 0x5A)) { // Windows PE/EXE/DLL (MZ)
            return true;
        }
        if (startsWith(b, 0x7F, 0x45, 0x4C, 0x46)) { // Linux ELF
            return true;
        }
        if (startsWith(b, 0xCA, 0xFE, 0xBA, 0xBE) || startsWith(b, 0xCF, 0xFA, 0xED, 0xFE)) { // Mach-O / Java class
            return true;
        }
        return startsWith(b, 0x23, 0x21); // Script shebang (#!)
    }

    public boolean isDangerousWebOrScript(byte[] b, String filename) {
        if (filename != null) {
            String lower = filename.toLowerCase(Locale.ROOT);
            int dotIndex = lower.lastIndexOf('.');
            if (dotIndex != -1 && DANGEROUS_EXTENSIONS.contains(lower.substring(dotIndex))) {
                return true;
            }
        }
        String snippet = new String(b, StandardCharsets.UTF_8).trim().toLowerCase(Locale.ROOT);
        return snippet.startsWith("<!doctype")
                || snippet.startsWith("<html")
                || snippet.startsWith("<svg")
                || snippet.startsWith("<script")
                || snippet.startsWith("<?xml")
                || snippet.startsWith("<?php");
    }
}
