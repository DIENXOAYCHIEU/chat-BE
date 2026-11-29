package com.dienxoaychieu.chat.common.converter;

import com.dienxoaychieu.chat.common.enums.NotificationStatusEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class NotificationStatusConverter extends AbstractEnumConverter<NotificationStatusEnum> {
    public NotificationStatusConverter() {
        super(NotificationStatusEnum.class, NotificationStatusEnum.NONE);
    }
}
