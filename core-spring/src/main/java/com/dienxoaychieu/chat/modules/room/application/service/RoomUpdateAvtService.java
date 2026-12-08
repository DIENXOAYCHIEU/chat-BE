package com.dienxoaychieu.chat.modules.room.application.service;

import com.dienxoaychieu.chat.common.port.FileStoragePort;
import com.dienxoaychieu.chat.modules.room.api.mapper.RoomMapper;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateAvtRequest;
import com.dienxoaychieu.chat.modules.room.domain.entity.Room;
import com.dienxoaychieu.chat.modules.room.domain.entity.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomRepository;
import com.dienxoaychieu.chat.modules.user.application.service.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.infrastructure.storage.ImageFileValidator;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dienxoaychieu.chat.modules.room.application.helper.RoomMemberValidator;

// Cập nhật ảnh đại diện cho phòng chat nhóm
@Service("roomUpdateAvtService")
@RequiredArgsConstructor
public class RoomUpdateAvtService implements UpdateUseCase<RoomResponse, RoomUpdateAvtRequest> {

    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final RoomQueryService roomQueryService;
    private final UserQueryService userQueryService;
    private final RoomMapper roomMapper;
    private final FileStoragePort fileStorage;
    private final ImageFileValidator imageFileValidator;
    private final RoomMemberValidator roomMemberValidator;

    @Override
    @Transactional
    public RoomResponse update(RoomUpdateAvtRequest request) {
        // 1. Kiểm tra định dạng và dung lượng file ảnh
        imageFileValidator.validate(request.getFile());

        // 2. Kiểm tra quyền và loại phòng
        User currentUser = userQueryService.getCurrentUser();
        Room room = roomQueryService.findEntityById(request.getRoomId());

        roomMemberValidator.validateGroupRoom(room, "Chỉ có thể đổi ảnh đại diện đối với phòng chat nhóm.");

        roomQueryService.validateMemberInRoom(room.getId(), currentUser.getId());

        // 3. Upload ảnh mới và lưu đường dẫn cũ để xóa
        String oldAvatarUrl = room.getAvatarUrl();
        String newAvatarUrl = fileStorage.uploadFile(request.getFile(), "room-avatars");

        room.setAvatarUrl(newAvatarUrl);
        Room savedRoom = roomRepository.save(room);

        // 4. Xóa ảnh cũ trên storage nếu tồn tại
        if (oldAvatarUrl != null && !oldAvatarUrl.isBlank()) {
            fileStorage.deleteFile(oldAvatarUrl);
        }

        List<RoomDetail> details = roomDetailRepository.findAllByRoomIdWithUser(savedRoom.getId());
        return roomMapper.toRoomResponse(savedRoom, details, currentUser.getId());
    }
}
