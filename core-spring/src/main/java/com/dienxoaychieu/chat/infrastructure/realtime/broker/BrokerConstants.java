package com.dienxoaychieu.chat.infrastructure.realtime.broker;

// Hằng số tên field Redis Stream và các tiền tố Redis Key dùng chung với Go Gateway & AI Worker
public final class BrokerConstants {

    // Tên field chuẩn trong bản ghi Redis Stream
    public static final String STREAM_FIELD_EVENT = "event";
    public static final String STREAM_FIELD_PAYLOAD = "payload";

    // Các tiền tố Redis Key dùng chung cho trạng thái trực tuyến và thành viên phòng
    public static final String ONLINE_USERS_KEY = "presence:online";
    public static final String LAST_SEEN_KEY_PREFIX = "presence:last_seen:";
    public static final String ROOM_MEMBERS_KEY_PREFIX = "room:members:";

    // Tiền tố Redis Key lưu danh sách thu hồi Access Token tạm thời theo TTL
    public static final String ACCESS_BLACKLIST_USER_PREFIX = "auth:blacklist:user:";
    public static final String ACCESS_BLACKLIST_USERNAME_PREFIX = "auth:blacklist:username:";

    private BrokerConstants() {
    }
}
