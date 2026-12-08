package com.dienxoaychieu.chat.infrastructure.realtime.events;

// Tên các sự kiện realtime thuộc nhóm tin nhắn và tương tác phòng chat
public final class MessageRealtimeEvents {

    public static final String TYPING_START = "TYPING_START";
    public static final String TYPING_STOP = "TYPING_STOP";
    public static final String NEW_MESSAGE = "NEW_MESSAGE";
    public static final String MESSAGE_UPDATED = "MESSAGE_UPDATED";
    public static final String MESSAGE_DELETED = "MESSAGE_DELETED";
    public static final String MESSAGE_REACTION_UPDATED = "MESSAGE_REACTION_UPDATED";
    public static final String MESSAGE_PINNED = "MESSAGE_PINNED";
    public static final String MESSAGE_UNPINNED = "MESSAGE_UNPINNED";

    private MessageRealtimeEvents() {
    }
}
