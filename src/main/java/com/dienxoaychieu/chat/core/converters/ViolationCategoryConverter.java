package com.dienxoaychieu.chat.core.converters;

import com.dienxoaychieu.chat.common.enums.ViolationCategoryEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class ViolationCategoryConverter extends AbstractEnumConverter<ViolationCategoryEnum> {
    public ViolationCategoryConverter() {
        super(ViolationCategoryEnum.class, ViolationCategoryEnum.OTHER);
    }
}