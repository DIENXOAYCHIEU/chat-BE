package com.dienxoaychieu.chat.common.converters;

import com.dienxoaychieu.chat.common.enums.NotificationTypeEnum;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

@Component
public class StringToNotificationTypeConverter implements Converter<String, NotificationTypeEnum> {

    @Override
    public NotificationTypeEnum convert(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }
        return NotificationTypeEnum.fromValue(source);
    }
}
