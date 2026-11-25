package com.dienxoaychieu.chat.common.converter;

import com.dienxoaychieu.chat.common.enums.MemberRoleEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class MemberRoleConverter extends AbstractEnumConverter<MemberRoleEnum> {
    public MemberRoleConverter() {
        super(MemberRoleEnum.class, MemberRoleEnum.MEMBER);
    }
}
