package com.dienxoaychieu.chat.core.converters;

import com.dienxoaychieu.chat.core.enums.NotificationTypeEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class NotificationTypeConverter extends AbstractEnumConverter<NotificationTypeEnum> {
    public NotificationTypeConverter() {
        super(NotificationTypeEnum.class, NotificationTypeEnum.SYSTEM);
    }
}
