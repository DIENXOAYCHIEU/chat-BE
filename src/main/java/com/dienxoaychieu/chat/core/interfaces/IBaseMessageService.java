package com.dienxoaychieu.chat.core.interfaces;

import com.dienxoaychieu.chat.core.entities.Message;
import java.util.List;

public interface IBaseMessageService {
    Message findEntityById(Long messageId);

    boolean existsInRoom(Long messageId, Long roomId);

    Message softDelete(Message message);

    Message softDeleteById(Long messageId);

    List<Message> findContextMessages(Long roomId, long targetMessageId, int window);
}
