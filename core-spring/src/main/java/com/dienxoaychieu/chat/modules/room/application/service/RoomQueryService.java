package com.dienxoaychieu.chat.modules.room.application.service;

import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import com.dienxoaychieu.chat.common.exception.ForbiddenException;
import com.dienxoaychieu.chat.modules.room.api.mapper.RoomMapper;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomMemberResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomResponse;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomRepository;
import com.dienxoaychieu.chat.modules.room.domain.enums.RoomTypeEnum;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomMemberValidator;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomResponseHelper;

// Truy vấn thông tin phòng chat, danh sách phòng và thành viên
@Service("roomQueryService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RoomQueryService {

    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final UserQueryService baseUserService;
    private final RoomMapper roomMapper;
    private final RoomResponseHelper roomResponseHelper;
    private final RoomMemberValidator roomMemberValidator;

    // Tìm thực thể phòng chat theo ID
    public Room findEntityById(Long roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy phòng chat với ID: " + roomId));
    }

    // Lấy thông tin chi tiết thành viên trong phòng
    public RoomDetail findMemberDetail(Long roomId, Long userId) {
        return roomDetailRepository.findByRoomIdAndUserIdAndStatus(roomId, userId, MemberStatusEnum.APPROVED)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thông tin thành viên trong phòng này."));
    }

    // Kiểm tra người dùng có phải thành viên hợp lệ của phòng không
    public void validateMemberInRoom(Long roomId, Long userId) {
        if (!roomDetailRepository.existsByRoomIdAndUserIdAndStatus(roomId, userId, MemberStatusEnum.APPROVED)) {
            throw new ForbiddenException("Bạn không có quyền truy cập phòng chat này.");
        }
    }

    // Lấy thông tin chi tiết phòng chat (kèm danh sách thành viên, tin nhắn cuối, số chưa đọc)
    public RoomResponse getRoomById(Long roomId) {
        User currentUser = baseUserService.getCurrentUser();
        Room room = findEntityById(roomId);

        validateMemberInRoom(roomId, currentUser.getId());

        return roomResponseHelper.toRoomResponse(room, currentUser.getId());
    }

    // Lấy danh sách tất cả phòng chat của người dùng hiện tại (phân trang)
    public Page<RoomResponse> getMyRooms(Pageable pageable) {
        User currentUser = baseUserService.getCurrentUser();
        Page<Room> roomPage = roomRepository.findRoomsByUserId(currentUser.getId(), pageable);
        return roomResponseHelper.toRoomResponsePage(roomPage, currentUser.getId());
    }

    // Lọc danh sách phòng chat của người dùng hiện tại theo loại phòng (PRIVATE / GROUP)
    public Page<RoomResponse> getMyRooms(Pageable pageable, RoomTypeEnum type) {
        User currentUser = baseUserService.getCurrentUser();
        Page<Room> roomPage = roomRepository.findRoomsByUserId(currentUser.getId(), type, pageable);
        return roomResponseHelper.toRoomResponsePage(roomPage, currentUser.getId());
    }

    // Tìm kiếm phòng chat theo tên nhóm hoặc tên thành viên khác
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
    public List<RoomMemberResponse> getRoomMembers(Long roomId) {
        User currentUser = baseUserService.getCurrentUser();
        findEntityById(roomId);

        validateMemberInRoom(roomId, currentUser.getId());

        List<RoomMemberResponse> members = roomDetailRepository.findAllByRoomIdWithUser(roomId).stream()
                .map(roomMapper::toRoomMemberResponse)
                .toList();
        roomResponseHelper.enrichMembersPresence(members);
        return members;
    }

    // Lấy danh sách yêu cầu tham gia đang chờ duyệt của nhóm (chỉ dành cho ADMIN)
    public List<RoomMemberResponse> getPendingRoomMembers(Long roomId) {
        User currentUser = baseUserService.getCurrentUser();
        Room room = findEntityById(roomId);

        roomMemberValidator.validateGroupAdmin(
                room, currentUser.getId(), "Chỉ quản trị viên (ADMIN) mới có quyền xem danh sách chờ duyệt."
        );

        return roomDetailRepository.findAllByRoomIdAndStatusWithUser(roomId, MemberStatusEnum.PENDING).stream()
                .map(roomMapper::toRoomMemberResponse)
                .toList();
    }
}
