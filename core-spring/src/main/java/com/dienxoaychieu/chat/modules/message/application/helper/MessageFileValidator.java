package com.dienxoaychieu.chat.modules.message.application.helper;

import com.dienxoaychieu.chat.modules.message.domain.enums.MessageTypeEnum;
import com.dienxoaychieu.chat.common.exception.BadRequestException;
import com.dienxoaychieu.chat.infrastructure.storage.FileMagicBytesDetector;
import com.dienxoaychieu.chat.common.constants.AppConstants;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component("messageFileValidator")
@RequiredArgsConstructor
public class MessageFileValidator {

    private final FileMagicBytesDetector magicBytesDetector;

    // Kiểm tra tệp và trả về MIME type thực tế (chỉ đọc InputStream 1 lần)
    public String validateAndDetectMime(MultipartFile file, MessageTypeEnum type) {
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("Tệp đính kèm không được để trống.");
        }

        MessageTypeEnum messageType = type != null ? type : MessageTypeEnum.FILE;
        if (messageType == MessageTypeEnum.TEXT || messageType == MessageTypeEnum.SYSTEM) {
            throw new BadRequestException("Loại tin nhắn không hỗ trợ đính kèm tệp.");
        }

        String detectedMime = magicBytesDetector.detectMimeType(file);
        if ("application/x-executable".equals(detectedMime)) {
            throw new BadRequestException("Không cho phép tải lên tệp thực thi hoặc mã lệnh.");
        }
        if (detectedMime == null) {
            throw new BadRequestException("Định dạng tệp không được hỗ trợ hoặc không hợp lệ.");
        }

        switch (messageType) {
            case IMAGE -> validateCategory(file, detectedMime, AppConstants.MAX_MESSAGE_IMAGE_SIZE,
                    AppConstants.ALLOWED_MESSAGE_IMAGE_TYPES, "ảnh (tối đa 10MB)");
            case VIDEO -> validateCategory(file, detectedMime, AppConstants.MAX_MESSAGE_VIDEO_SIZE,
                    AppConstants.ALLOWED_MESSAGE_VIDEO_TYPES, "video (tối đa 25MB)");
            case AUDIO -> validateCategory(file, detectedMime, AppConstants.MAX_MESSAGE_AUDIO_SIZE,
                    AppConstants.ALLOWED_MESSAGE_AUDIO_TYPES, "âm thanh (tối đa 15MB)");
            case FILE -> validateFileCategory(file, detectedMime);
            default -> throw new BadRequestException("Loại tệp đính kèm không hợp lệ.");
        }

        return detectedMime;
    }

    private void validateCategory(
            MultipartFile file,
            String detectedMime,
            long maxSize,
            Set<String> allowedTypes,
            String label
    ) {
        if (file.getSize() > maxSize) {
            throw new BadRequestException("Kích thước tệp " + label + " vượt quá giới hạn cho phép.");
        }
        if (!allowedTypes.contains(detectedMime)) {
            throw new BadRequestException("Nội dung tệp thực tế không hợp lệ cho loại " + label + ".");
        }
    }

    private void validateFileCategory(MultipartFile file, String detectedMime) {
        if (file.getSize() > AppConstants.MAX_MESSAGE_FILE_SIZE) {
            throw new BadRequestException("Kích thước tài liệu đính kèm không được vượt quá 20MB.");
        }
        boolean allowed = AppConstants.ALLOWED_MESSAGE_DOCUMENT_TYPES.contains(detectedMime)
                || AppConstants.ALLOWED_MESSAGE_IMAGE_TYPES.contains(detectedMime)
                || AppConstants.ALLOWED_MESSAGE_AUDIO_TYPES.contains(detectedMime)
                || AppConstants.ALLOWED_MESSAGE_VIDEO_TYPES.contains(detectedMime);
        if (!allowed) {
            throw new BadRequestException("Định dạng tài liệu đính kèm không được hỗ trợ.");
        }
    }
}
