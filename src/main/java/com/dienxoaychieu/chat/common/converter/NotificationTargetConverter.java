package com.dienxoaychieu.chat.common.converter;

import com.dienxoaychieu.chat.common.enums.NotificationTargetEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class NotificationTargetConverter extends AbstractEnumConverter<NotificationTargetEnum> {
    public NotificationTargetConverter() {
        super(NotificationTargetEnum.class, NotificationTargetEnum.SPECIFIC);
    }
}
