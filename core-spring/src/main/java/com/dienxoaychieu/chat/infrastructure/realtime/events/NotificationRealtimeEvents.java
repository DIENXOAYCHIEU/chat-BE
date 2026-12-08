package com.dienxoaychieu.chat.infrastructure.realtime.events;

// Tên các sự kiện realtime thuộc nhóm thông báo
public final class NotificationRealtimeEvents {

    public static final String NEW_NOTIFICATION = "NEW_NOTIFICATION";
    public static final String NOTIFICATION_UPDATED = "NOTIFICATION_UPDATED";
    public static final String NOTIFICATION_READ = "NOTIFICATION_READ";
    public static final String NOTIFICATION_DELETED = "NOTIFICATION_DELETED";
    public static final String NOTIFICATIONS_READ_ALL = "NOTIFICATIONS_READ_ALL";
    public static final String ROOM_MESSAGE_NOTIFICATIONS_READ = "ROOM_MESSAGE_NOTIFICATIONS_READ";

    private NotificationRealtimeEvents() {
    }
}
