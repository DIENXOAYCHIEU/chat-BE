package com.dienxoaychieu.chat.modules.message.application.helper;

import com.dienxoaychieu.chat.modules.message.domain.entity.Message;
import com.dienxoaychieu.chat.modules.moderation.domain.entity.BannedWord;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import java.util.List;
import java.util.Optional;
import lombok.Builder;

@Builder
public record MessageDispatchContext(
        Message savedMessage,
        Room room,
        User currentUser,
        Optional<BannedWord> softBannedWord,
        List<RoomDetail> roomDetails,
        List<Long> validMentions,
        String previewText
) {}
