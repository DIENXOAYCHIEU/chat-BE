package com.dienxoaychieu.chat.modules.moderation.application.helper;

import com.dienxoaychieu.chat.modules.message.application.service.BaseMessageRealtimeService;
import com.dienxoaychieu.chat.modules.moderation.api.dto.response.AdminModerationMessageResponse;
import com.dienxoaychieu.chat.infrastructure.realtime.transport.BaseRealtimeService;
import org.springframework.stereotype.Component;

// Phát sự kiện realtime khi quản trị viên xóa tin nhắn vi phạm
@Component
public class AdminModerationRealtimeHelper
        extends BaseMessageRealtimeService<AdminModerationMessageResponse, Object> {

    public AdminModerationRealtimeHelper(BaseRealtimeService baseRealtimeService) {
        super(baseRealtimeService);
    }
}
