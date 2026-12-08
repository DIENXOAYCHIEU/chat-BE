package com.dienxoaychieu.chat.modules.room.application;

import com.dienxoaychieu.chat.infrastructure.storage.FileStoragePort;
import com.dienxoaychieu.chat.modules.room.api.mapper.RoomMapper;
import com.dienxoaychieu.chat.modules.room.api.dto.response.RoomResponse;
import com.dienxoaychieu.chat.modules.room.api.dto.request.RoomUpdateBgRequest;
import com.dienxoaychieu.chat.modules.room.domain.model.Room;
import com.dienxoaychieu.chat.modules.room.domain.model.RoomDetail;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomRepository;
import com.dienxoaychieu.chat.modules.user.application.UserQueryService;
import com.dienxoaychieu.chat.modules.user.domain.model.User;
import com.dienxoaychieu.chat.infrastructure.storage.ImageFileValidator;
import com.dienxoaychieu.chat.common.usecase.UpdateUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

// Cập nhật ảnh nền cho phòng chat
@Service("roomUpdateBgService")
@RequiredArgsConstructor
public class RoomUpdateBgService implements UpdateUseCase<RoomResponse, RoomUpdateBgRequest> {

    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final RoomQueryService roomQueryService;
    private final UserQueryService userQueryService;
    private final RoomMapper roomMapper;
    private final FileStoragePort fileStorage;
    private final ImageFileValidator imageFileValidator;

    @Override
    @Transactional
    public RoomResponse update(RoomUpdateBgRequest request) {
        // 1. Kiểm tra định dạng và dung lượng file ảnh
        imageFileValidator.validate(request.getFile());

        // 2. Kiểm tra thông tin user và quyền thành viên trong phòng
        User currentUser = userQueryService.getCurrentUser();
        Room room = roomQueryService.findEntityById(request.getRoomId());

        roomQueryService.validateMemberInRoom(room.getId(), currentUser.getId());

        // 3. Upload ảnh nền mới và lưu đường dẫn ảnh nền cũ
        String oldBgUrl = room.getBgUrl();
        String newBgUrl = fileStorage.uploadFile(request.getFile(), "room-backgrounds");

        room.setBgUrl(newBgUrl);
        Room savedRoom = roomRepository.save(room);

        // 4. Xóa ảnh nền cũ trên storage nếu tồn tại
        if (oldBgUrl != null && !oldBgUrl.isBlank()) {
            fileStorage.deleteFile(oldBgUrl);
        }

        List<RoomDetail> details = roomDetailRepository.findAllByRoomIdWithUser(savedRoom.getId());
        return roomMapper.toRoomResponse(savedRoom, details, currentUser.getId());
    }
}
