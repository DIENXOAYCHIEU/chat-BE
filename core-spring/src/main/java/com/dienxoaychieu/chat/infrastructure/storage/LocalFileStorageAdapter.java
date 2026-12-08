package com.dienxoaychieu.chat.infrastructure.storage;

import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.infrastructure.properties.AppProperties;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import com.dienxoaychieu.chat.common.port.FileStoragePort;

// Quản lý lưu trữ và xóa tệp vật lý ở thư mục ngoài project (cấu hình qua biến môi trường APP_STORAGE_LOCAL_DIR)
@Slf4j
@Service
@RequiredArgsConstructor
public class LocalFileStorageAdapter implements FileStoragePort {

    private final AppProperties appProperties;

    // Lưu tệp tải lên vào thư mục con chỉ định và trả về đường dẫn URL tương đối
    @Override
    public String uploadFile(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Tệp tải lên không được để trống.");
        }

        try {
            Path rootLocation = resolveRootLocation();
            Path targetDir = rootLocation.resolve(folder).normalize();

            // Ngăn chặn lỗ hổng Path Traversal (VD: folder chứa "../")
            if (!targetDir.startsWith(rootLocation)) {
                throw new BadRequestException("Đường dẫn thư mục lưu trữ không hợp lệ.");
            }

            Files.createDirectories(targetDir);

            String originalFilename = StringUtils.cleanPath(
                    file.getOriginalFilename() != null ? file.getOriginalFilename() : "file.jpg"
            );
            String extension = originalFilename.contains(".")
                    ? originalFilename.substring(originalFilename.lastIndexOf("."))
                    : ".jpg";

            String newFileName = UUID.randomUUID() + extension;
            Path targetLocation = targetDir.resolve(newFileName).normalize();

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, targetLocation, StandardCopyOption.REPLACE_EXISTING);
            }

            return normalizePublicBaseUrl() + "/" + folder + "/" + newFileName;
        } catch (IOException ex) {
            throw new BadRequestException("Không thể lưu file: " + ex.getMessage());
        }
    }

    // Xóa tệp vật lý khỏi ổ đĩa theo đường dẫn URL tương đối (an toàn trong phạm vi localDir)
    @Override
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) {
            return;
        }
        try {
            Path rootLocation = resolveRootLocation();
            String baseUrl = normalizePublicBaseUrl();
            String relativePath = fileUrl.startsWith(baseUrl + "/")
                    ? fileUrl.substring(baseUrl.length() + 1)
                    : (fileUrl.startsWith("/") ? fileUrl.substring(1) : fileUrl);

            Path filePath = rootLocation.resolve(relativePath).normalize();

            // Chỉ cho phép xóa các tệp nằm bên trong thư mục cấu hình
            if (!filePath.startsWith(rootLocation)) {
                log.warn("Từ chối xóa tệp ngoài thư mục lưu trữ: {}", fileUrl);
                return;
            }

            Files.deleteIfExists(filePath);
        } catch (IOException ex) {
            log.warn("Không thể xóa tệp cũ {}: {}", fileUrl, ex.getMessage());
        }
    }

    private Path resolveRootLocation() {
        return Paths.get(appProperties.getStorage().getLocalDir()).toAbsolutePath().normalize();
    }

    private String normalizePublicBaseUrl() {
        String base = appProperties.getStorage().getPublicBaseUrl();
        if (base == null || base.isBlank()) {
            return "/uploads";
        }
        String trimmed = base.trim();
        if (!trimmed.startsWith("/")) {
            trimmed = "/" + trimmed;
        }
        return trimmed.endsWith("/") ? trimmed.substring(0, trimmed.length() - 1) : trimmed;
    }
}
