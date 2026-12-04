package com.dienxoaychieu.chat.core.converters;

import com.dienxoaychieu.chat.core.enums.NotificationTargetEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class NotificationTargetConverter extends AbstractEnumConverter<NotificationTargetEnum> {
    public NotificationTargetConverter() {
        super(NotificationTargetEnum.class, NotificationTargetEnum.SPECIFIC);
    }
}
