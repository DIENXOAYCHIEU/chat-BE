package com.dienxoaychieu.chat.core.websocket;

public final class WebSocketDestinations {

    public static final String ENDPOINT = "/ws";
    public static final String APPLICATION_PREFIX = "/app";
    public static final String USER_PREFIX = "/user";
    public static final String USER_NOTIFICATIONS = "/queue/notifications";
    public static final String USER_NOTIFICATIONS_SUBSCRIPTION = "/user/queue/notifications";
    public static final String GLOBAL_NOTIFICATIONS = "/topic/notifications.global";
    public static final String ROOM_MESSAGES_PREFIX = "/topic/rooms.";
    public static final String PRESENCE = "/topic/presence";

    private WebSocketDestinations() {
    }

    public static String roomMessages(Long roomId) {
        return ROOM_MESSAGES_PREFIX + roomId;
    }
}
