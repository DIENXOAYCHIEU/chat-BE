package com.dienxoaychieu.chat.core.interfaces;

import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;

public interface IBaseRoomService {

    // Tìm thực thể phòng chat theo ID (ném lỗi nếu không tồn tại)
    Room findEntityById(Long roomId);

    // Lấy thông tin chi tiết thành viên (vai trò, biệt danh, trạng thái tắt tiếng) trong phòng
    RoomDetail findMemberDetail(Long roomId, Long userId);

    // Kiểm tra người dùng có phải là thành viên hợp lệ của phòng chat hay không
    void validateMemberInRoom(Long roomId, Long userId);

    // Cập nhật trạng thái khóa/mở khóa phòng chat kèm lý do (dùng cho Admin/Moderation)
    void setRoomLock(Room room, boolean locked, String reason);
}
