package com.dienxoaychieu.chat.common.converter;

import com.dienxoaychieu.chat.common.enums.RoleEnum;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class RoleConverter implements AttributeConverter<RoleEnum, String> {

    @Override
    public String convertToDatabaseColumn(RoleEnum attribute) {
        return attribute != null ? attribute.name() : null;
    }

    @Override
    public RoleEnum convertToEntityAttribute(String dbData) {
        if (dbData == null || dbData.trim().isEmpty()) {
            return null;
        }
        try {
            return RoleEnum.valueOf(dbData.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return RoleEnum.USER;
        }
    }
}