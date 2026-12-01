package com.dienxoaychieu.chat.common.converter;

import com.dienxoaychieu.chat.common.enums.ModerationActionEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ModerationActionConverter extends AbstractEnumConverter<ModerationActionEnum> {
    public ModerationActionConverter() {
        super(ModerationActionEnum.class, ModerationActionEnum.NONE);
    }
}