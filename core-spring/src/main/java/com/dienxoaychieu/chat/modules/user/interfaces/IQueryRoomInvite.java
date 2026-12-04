package com.dienxoaychieu.chat.modules.user.interfaces;

import com.dienxoaychieu.chat.core.entities.RoomInvite;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomInvitePreviewResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomInviteResponse;
import java.util.List;

public interface IQueryRoomInvite {

    // Tìm và kiểm tra tính hợp lệ của mã mời dành cho phòng nhóm
    RoomInvite findValidGroupInviteByCode(String code);

    // Lấy danh sách mã mời của phòng (chỉ dành cho ADMIN)
    List<RoomInviteResponse> getRoomInvites(Long roomId);

    // Xem trước thông tin phòng từ mã mời trước khi tham gia
    RoomInvitePreviewResponse previewInviteByCode(String code);
}
