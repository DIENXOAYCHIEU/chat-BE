package com.dienxoaychieu.chat.core.converters;

import com.dienxoaychieu.chat.core.enums.MessageTypeEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class MessageTypeConverter extends AbstractEnumConverter<MessageTypeEnum> {
    public MessageTypeConverter() {
        super(MessageTypeEnum.class, MessageTypeEnum.TEXT);
    }
}
