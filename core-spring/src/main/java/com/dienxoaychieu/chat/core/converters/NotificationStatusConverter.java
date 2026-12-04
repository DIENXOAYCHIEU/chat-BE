package com.dienxoaychieu.chat.core.converters;

import com.dienxoaychieu.chat.core.enums.NotificationStatusEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class NotificationStatusConverter extends AbstractEnumConverter<NotificationStatusEnum> {
    public NotificationStatusConverter() {
        super(NotificationStatusEnum.class, NotificationStatusEnum.NONE);
    }
}
