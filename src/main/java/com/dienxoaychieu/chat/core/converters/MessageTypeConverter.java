package com.dienxoaychieu.chat.core.converters;

import com.dienxoaychieu.chat.common.enums.MessageTypeEnum;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class MessageTypeConverter extends AbstractEnumConverter<MessageTypeEnum> {
    public MessageTypeConverter() {
        super(MessageTypeEnum.class, MessageTypeEnum.TEXT);
    }
}
