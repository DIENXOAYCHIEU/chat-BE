package com.dienxoaychieu.chat.common.converter;

import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class NotificationTypeConverter extends AbstractEnumConverter<NotificationTypeEnum> {
    public NotificationTypeConverter() {
        super(NotificationTypeEnum.class, NotificationTypeEnum.SYSTEM);
    }
}
