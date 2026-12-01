package com.dienxoaychieu.chat.common.converter;

import com.dienxoaychieu.chat.common.enums.ModerationTargetTypeEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ModerationTargetTypeConverter extends AbstractEnumConverter<ModerationTargetTypeEnum> {
    public ModerationTargetTypeConverter() {
        super(ModerationTargetTypeEnum.class, ModerationTargetTypeEnum.MESSAGE);
    }
}