package com.dienxoaychieu.chat.common.converter;

import com.dienxoaychieu.chat.common.enums.RoleEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class RoleConverter extends AbstractEnumConverter<RoleEnum> {
    public RoleConverter() {
        super(RoleEnum.class, RoleEnum.USER);
    }
}
