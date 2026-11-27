package com.dienxoaychieu.chat.interfaces;

import org.springframework.web.multipart.MultipartFile;

public interface IFileStorage {
    String uploadFile(MultipartFile file, String folder);
    void deleteFile(String fileUrl);
}
