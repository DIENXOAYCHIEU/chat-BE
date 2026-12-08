package com.dienxoaychieu.chat.infrastructure.storage;

import com.dienxoaychieu.chat.infrastructure.storage.FileStoragePort;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

// Quản lý lưu trữ và xóa tệp vật lý cục bộ trong thư mục upload cấu hình
@Slf4j
@Service
public class LocalFileStorageService implements FileStoragePort {

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    // Lưu tệp tải lên vào thư mục con chỉ định và trả về đường dẫn URL tương đối
    public String uploadFile(MultipartFile file, String folder) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Tệp tải lên không được để trống.");
        }

        try {
            Path rootLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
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

            return "/" + uploadDir + "/" + folder + "/" + newFileName;
        } catch (IOException ex) {
            throw new BadRequestException("Không thể lưu file: " + ex.getMessage());
        }
    }

    // Xóa tệp vật lý khỏi ổ đĩa theo đường dẫn URL tương đối (an toàn trong phạm vi uploadDir)
    public void deleteFile(String fileUrl) {
        if (fileUrl == null || fileUrl.isBlank()) {
            return;
        }
        try {
            Path rootLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
            String relativePath = fileUrl.startsWith("/") ? fileUrl.substring(1) : fileUrl;
            Path filePath = Paths.get(relativePath).toAbsolutePath().normalize();

            // Chỉ cho phép xóa các tệp nằm bên trong thư mục uploadDir
            if (!filePath.startsWith(rootLocation)) {
                log.warn("Từ chối xóa tệp ngoài thư mục upload: {}", fileUrl);
                return;
            }

            Files.deleteIfExists(filePath);
        } catch (IOException ex) {
            log.warn("Không thể xóa tệp cũ {}: {}", fileUrl, ex.getMessage());
        }
    }
}
