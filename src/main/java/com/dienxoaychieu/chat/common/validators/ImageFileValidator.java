package com.dienxoaychieu.chat.common.validators;

import com.dienxoaychieu.chat.common.constants.AppConstants;
import com.dienxoaychieu.chat.common.interfaces.IValidate;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

@Component("imageFileValidator")
public class ImageFileValidator implements IValidate<MultipartFile> {

    @Override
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
    }
}