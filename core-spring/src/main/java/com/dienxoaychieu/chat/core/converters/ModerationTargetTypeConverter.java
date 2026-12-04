package com.dienxoaychieu.chat.core.converters;

import com.dienxoaychieu.chat.core.enums.ModerationTargetTypeEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ModerationTargetTypeConverter extends AbstractEnumConverter<ModerationTargetTypeEnum> {
    public ModerationTargetTypeConverter() {
        super(ModerationTargetTypeEnum.class, ModerationTargetTypeEnum.MESSAGE);
    }
}
