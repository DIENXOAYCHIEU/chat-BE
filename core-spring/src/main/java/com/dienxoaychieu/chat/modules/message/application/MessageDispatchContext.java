package com.dienxoaychieu.chat.modules.message.application;

import com.dienxoaychieu.chat.modules.message.domain.model.Message;
import com.dienxoaychieu.chat.modules.moderation.domain.model.BannedWord;
import com.dienxoaychieu.chat.modules.room.domain.model.Room;
import com.dienxoaychieu.chat.modules.room.domain.model.RoomDetail;
import com.dienxoaychieu.chat.modules.user.domain.model.User;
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
