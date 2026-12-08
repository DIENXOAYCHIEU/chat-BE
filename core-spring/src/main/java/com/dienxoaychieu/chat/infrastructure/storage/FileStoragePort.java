package com.dienxoaychieu.chat.infrastructure.storage;

import org.springframework.web.multipart.MultipartFile;

// Interface trừu tượng lưu trữ tệp (dễ dàng hoán đổi Local -> S3/MinIO theo SOLID DIP/OCP)
public interface FileStoragePort {

    String uploadFile(MultipartFile file, String folder);

    void deleteFile(String fileUrl);
}
