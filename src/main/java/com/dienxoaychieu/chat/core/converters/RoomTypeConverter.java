package com.dienxoaychieu.chat.core.converters;

import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class RoomTypeConverter extends AbstractEnumConverter<RoomTypeEnum> {
    public RoomTypeConverter() {
        super(RoomTypeEnum.class, RoomTypeEnum.PRIVATE);
    }
}
