package com.dienxoaychieu.chat.common.converter;

import com.dienxoaychieu.chat.common.enums.ModerationStatusEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ModerationStatusConverter extends AbstractEnumConverter<ModerationStatusEnum> {
    public ModerationStatusConverter() {
        super(ModerationStatusEnum.class, ModerationStatusEnum.PENDING);
    }
}