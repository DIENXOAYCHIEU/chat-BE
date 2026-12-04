package com.dienxoaychieu.chat.modules.admin.helpers.moderation;

import com.dienxoaychieu.chat.core.services.realtime.BaseRealtimeService;
import com.dienxoaychieu.chat.core.services.message.BaseMessageRealtimeService;
import com.dienxoaychieu.chat.modules.admin.dtos.moderation.AdminModerationMessageResponse;
import org.springframework.stereotype.Component;

// Phát sự kiện realtime khi quản trị viên xóa tin nhắn vi phạm
@Component
public class AdminModerationRealtimeHelper
        extends BaseMessageRealtimeService<AdminModerationMessageResponse, Object> {

    public AdminModerationRealtimeHelper(BaseRealtimeService baseRealtimeService) {
        super(baseRealtimeService);
    }
}
