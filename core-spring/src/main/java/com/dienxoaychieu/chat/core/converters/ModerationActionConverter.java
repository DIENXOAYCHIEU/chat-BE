package com.dienxoaychieu.chat.core.converters;

import com.dienxoaychieu.chat.core.enums.ModerationActionEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ModerationActionConverter extends AbstractEnumConverter<ModerationActionEnum> {
    public ModerationActionConverter() {
        super(ModerationActionEnum.class, ModerationActionEnum.NONE);
    }
}
