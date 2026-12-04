package com.dienxoaychieu.chat.core.broker;

import java.util.Set;

public final class BrokerConstants {

    // Các loại sự kiện từ Go Gateway đẩy vào Redis Stream (chat:inbound)
    public static final String EVENT_MESSAGE = "MESSAGE";
    public static final String EVENT_TYPING_START = "TYPING_START";
    public static final String EVENT_TYPING_STOP = "TYPING_STOP";
    public static final String EVENT_READ_RECEIPT = "READ_RECEIPT";
    public static final String EVENT_PING = "PING";

    public static final Set<String> SUPPORTED_INBOUND_EVENTS = Set.of(
            EVENT_MESSAGE,
            EVENT_TYPING_START,
            EVENT_TYPING_STOP,
            EVENT_READ_RECEIPT,
            EVENT_PING
    );

    // Tên field chuẩn trong bản ghi Redis Stream
    public static final String STREAM_FIELD_EVENT = "event";
    public static final String STREAM_FIELD_PAYLOAD = "payload";

    // Các tiền tố Redis Key dùng chung giữa Spring Boot & Go Gateway
    public static final String ONLINE_USERS_KEY = "presence:online";
    public static final String LAST_SEEN_KEY_PREFIX = "presence:last_seen:";
    public static final String ROOM_MEMBERS_KEY_PREFIX = "room:members:";

    // Tiền tố Redis Key lưu danh sách thu hồi Access Token tạm thời theo TTL
    public static final String ACCESS_BLACKLIST_USER_PREFIX = "auth:blacklist:user:";
    public static final String ACCESS_BLACKLIST_USERNAME_PREFIX = "auth:blacklist:username:";

    private BrokerConstants() {
    }
}
