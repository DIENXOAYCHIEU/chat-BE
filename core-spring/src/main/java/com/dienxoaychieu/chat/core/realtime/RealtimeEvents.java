package com.dienxoaychieu.chat.core.realtime;

public final class RealtimeEvents {

    public static final String TYPING_START = "TYPING_START";
    public static final String TYPING_STOP = "TYPING_STOP";
    public static final String NEW_MESSAGE = "NEW_MESSAGE";
    public static final String MESSAGE_UPDATED = "MESSAGE_UPDATED";
    public static final String MESSAGE_DELETED = "MESSAGE_DELETED";
    public static final String MESSAGE_REACTION_UPDATED = "MESSAGE_REACTION_UPDATED";
    public static final String MESSAGE_PINNED = "MESSAGE_PINNED";
    public static final String MESSAGE_UNPINNED = "MESSAGE_UNPINNED";
    public static final String NEW_NOTIFICATION = "NEW_NOTIFICATION";
    public static final String NOTIFICATION_UPDATED = "NOTIFICATION_UPDATED";
    public static final String NOTIFICATION_READ = "NOTIFICATION_READ";
    public static final String NOTIFICATION_DELETED = "NOTIFICATION_DELETED";
    public static final String NOTIFICATIONS_READ_ALL = "NOTIFICATIONS_READ_ALL";
    public static final String ROOM_MESSAGE_NOTIFICATIONS_READ = "ROOM_MESSAGE_NOTIFICATIONS_READ";
    public static final String USER_ONLINE = "USER_ONLINE";
    public static final String USER_OFFLINE = "USER_OFFLINE";
    public static final String FORCE_DISCONNECT = "FORCE_DISCONNECT";

    private RealtimeEvents() {
    }
}
