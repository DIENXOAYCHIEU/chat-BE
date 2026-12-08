package com.dienxoaychieu.chat.infrastructure.realtime.transport;

public final class RealtimeDestinations {

    public static final String USER_NOTIFICATIONS = "/queue/notifications";
    public static final String USER_CONTROL = "/queue/control";
    public static final String GLOBAL_NOTIFICATIONS = "/topic/notifications.global";
    public static final String ROOM_MESSAGES_PREFIX = "/topic/rooms.";
    public static final String PRESENCE = "/topic/presence";

    private RealtimeDestinations() {
    }

    public static String roomMessages(Long roomId) {
        return ROOM_MESSAGES_PREFIX + roomId;
    }
}
