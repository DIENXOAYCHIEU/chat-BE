package com.dienxoaychieu.chat.infrastructure.storage;

import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.common.constants.AppConstants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component("imageFileValidator")
@RequiredArgsConstructor
public class ImageFileValidator {

    private final FileMagicBytesDetector magicBytesDetector;

    // Kiểm tra kích thước, Content-Type và magic bytes thực tế của tệp ảnh tải lên
    public void validate(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Vui lòng chọn tệp hình ảnh");
        }
        if (file.getSize() > AppConstants.MAX_IMAGE_FILE_SIZE) {
            throw new BadRequestException("Kích thước ảnh không được vượt quá 5MB");
        }
        String contentType = file.getContentType();
        if (contentType == null || !AppConstants.ALLOWED_IMAGE_CONTENT_TYPES.contains(contentType.toLowerCase())) {
            throw new BadRequestException("Chỉ chấp nhận ảnh định dạng JPG, PNG hoặc WEBP");
        }
        String detectedMime = magicBytesDetector.detectMimeType(file);
        if (detectedMime == null || !AppConstants.ALLOWED_IMAGE_CONTENT_TYPES.contains(detectedMime)) {
            throw new BadRequestException("Nội dung tệp không khớp với định dạng ảnh JPG, PNG hoặc WEBP");
        }
    }
}
