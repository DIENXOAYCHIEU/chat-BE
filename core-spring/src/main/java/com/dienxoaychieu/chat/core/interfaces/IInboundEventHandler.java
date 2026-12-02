package com.dienxoaychieu.chat.core.interfaces;

import com.dienxoaychieu.chat.core.entities.User;
import java.util.Set;
import tools.jackson.databind.JsonNode;

public interface IInboundEventHandler {

    Set<String> supportedEvents();

    void handle(User user, Long roomId, String event, JsonNode data);
}
