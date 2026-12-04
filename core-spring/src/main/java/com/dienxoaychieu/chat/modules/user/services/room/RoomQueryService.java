package com.dienxoaychieu.chat.modules.user.services.room;

import com.dienxoaychieu.chat.common.enums.MemberRoleEnum;
import com.dienxoaychieu.chat.common.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.common.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.interfaces.IBaseRoomService;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.repositories.RoomRepository;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.modules.user.interfaces.IQueryRoom;
import com.dienxoaychieu.chat.modules.user.mappers.RoomMapper;
import com.dienxoaychieu.chat.modules.user.services.room.helper.RoomResponseHelper;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("roomQueryService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomQueryService implements IQueryRoom {

    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final IBaseRoomService baseRoomService;
    private final IBaseUserService baseUserService;
    private final RoomMapper roomMapper;
    private final RoomResponseHelper roomResponseHelper;

    // Tìm thực thể phòng chat theo ID
    @Override
    public Room findEntityById(Long roomId) {
        return baseRoomService.findEntityById(roomId);
    }

    // Lấy thông tin chi tiết thành viên trong phòng
    @Override
    public RoomDetail findMemberDetail(Long roomId, Long userId) {
        return baseRoomService.findMemberDetail(roomId, userId);
    }

    // Kiểm tra người dùng có phải thành viên hợp lệ của phòng không
    @Override
    public void validateMemberInRoom(Long roomId, Long userId) {
        baseRoomService.validateMemberInRoom(roomId, userId);
    }

    // Lấy thông tin chi tiết phòng chat (kèm danh sách thành viên, tin nhắn cuối, số chưa đọc)
    @Override
    public RoomResponse getRoomById(Long roomId) {
        User currentUser = baseUserService.getCurrentUser();
        Room room = findEntityById(roomId);

        validateMemberInRoom(roomId, currentUser.getId());

        return roomResponseHelper.toRoomResponse(room, currentUser.getId());
    }

    // Lấy danh sách tất cả phòng chat của người dùng hiện tại (phân trang)
    @Override
    public Page<RoomResponse> getMyRooms(Pageable pageable) {
        User currentUser = baseUserService.getCurrentUser();
        Page<Room> roomPage = roomRepository.findRoomsByUserId(currentUser.getId(), pageable);
        return roomResponseHelper.toRoomResponsePage(roomPage, currentUser.getId());
    }

    // Lọc danh sách phòng chat của người dùng hiện tại theo loại phòng (PRIVATE / GROUP)
    @Override
    public Page<RoomResponse> getMyRooms(Pageable pageable, RoomTypeEnum type) {
        User currentUser = baseUserService.getCurrentUser();
        Page<Room> roomPage = roomRepository.findRoomsByUserId(currentUser.getId(), type, pageable);
        return roomResponseHelper.toRoomResponsePage(roomPage, currentUser.getId());
    }

    // Tìm kiếm phòng chat theo tên nhóm hoặc tên thành viên khác
    @Override
    public Page<RoomResponse> searchMyRooms(String keyword, Pageable pageable) {
        User currentUser = baseUserService.getCurrentUser();

        if (keyword == null || keyword.trim().isEmpty()) {
            return getMyRooms(pageable);
        }

        Page<Room> roomPage = roomRepository.searchUserRoomsByName(
                currentUser.getId(),
                keyword.trim(),
                pageable
        );
        return roomResponseHelper.toRoomResponsePage(roomPage, currentUser.getId());
    }

    // Lấy danh sách thành viên hiện tại của một phòng chat
    @Override
    public List<RoomMemberResponse> getRoomMembers(Long roomId) {
        User currentUser = baseUserService.getCurrentUser();
        findEntityById(roomId);

        validateMemberInRoom(roomId, currentUser.getId());

        return roomDetailRepository.findAllByRoomIdWithUser(roomId).stream()
                .map(roomMapper::toRoomMemberResponse)
                .toList();
    }

    // Lấy danh sách yêu cầu tham gia đang chờ duyệt của nhóm (chỉ dành cho ADMIN)
    @Override
    public List<RoomMemberResponse> getPendingRoomMembers(Long roomId) {
        User currentUser = baseUserService.getCurrentUser();
        Room room = findEntityById(roomId);

        if (room.getType() != RoomTypeEnum.GROUP) {
            throw new BadRequestException("Tính năng hàng đợi duyệt chỉ áp dụng cho phòng chat nhóm.");
        }

        RoomDetail currentMember = findMemberDetail(roomId, currentUser.getId());
        if (currentMember.getRole() != MemberRoleEnum.ADMIN) {
            throw new ForbiddenException("Chỉ quản trị viên (ADMIN) mới có quyền xem danh sách chờ duyệt.");
        }

        return roomDetailRepository.findAllByRoomIdAndStatusWithUser(roomId, MemberStatusEnum.PENDING).stream()
                .map(roomMapper::toRoomMemberResponse)
                .toList();
    }
}
