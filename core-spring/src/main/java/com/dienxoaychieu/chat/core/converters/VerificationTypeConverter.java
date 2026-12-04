package com.dienxoaychieu.chat.core.converters;

import com.dienxoaychieu.chat.common.enums.VerificationTypeEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class VerificationTypeConverter extends AbstractEnumConverter<VerificationTypeEnum> {

    public VerificationTypeConverter() {
        super(VerificationTypeEnum.class, VerificationTypeEnum.EMAIL_VERIFICATION);
    }
}
