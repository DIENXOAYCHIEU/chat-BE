package com.dienxoaychieu.chat.modules.user.helpers.message;

import com.dienxoaychieu.chat.core.entities.BannedWord;
import com.dienxoaychieu.chat.core.entities.Message;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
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
