package com.dienxoaychieu.chat.modules.user.services.room;

import com.dienxoaychieu.chat.modules.user.dtos.room.RoomResponse;
import com.dienxoaychieu.chat.modules.user.dtos.room.RoomUpdateBgRequest;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomDetail;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.IFileStorage;
import com.dienxoaychieu.chat.modules.user.interfaces.IQueryRoom;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.common.interfaces.IUpdate;
import com.dienxoaychieu.chat.common.interfaces.IValidate;
import com.dienxoaychieu.chat.modules.user.mappers.RoomMapper;
import com.dienxoaychieu.chat.core.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.core.repositories.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service("roomUpdateBgService")
@RequiredArgsConstructor
public class RoomUpdateBgService implements IUpdate<RoomResponse, RoomUpdateBgRequest> {

    private final RoomRepository roomRepository;
    private final RoomDetailRepository roomDetailRepository;
    private final IQueryRoom roomQueryService;
    private final IBaseUserService userQueryService;
    private final RoomMapper roomMapper;
    private final IFileStorage fileStorage;

    @Qualifier("imageFileValidator")
    private final IValidate<MultipartFile> imageFileValidator;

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
