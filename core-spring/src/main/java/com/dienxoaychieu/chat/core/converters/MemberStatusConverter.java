package com.dienxoaychieu.chat.core.converters;

import com.dienxoaychieu.chat.common.enums.MemberStatusEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class MemberStatusConverter extends AbstractEnumConverter<MemberStatusEnum> {
    public MemberStatusConverter() {
        super(MemberStatusEnum.class, MemberStatusEnum.APPROVED);
    }
}
