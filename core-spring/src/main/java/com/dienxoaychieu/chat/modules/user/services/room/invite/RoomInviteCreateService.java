package com.dienxoaychieu.chat.modules.user.services.room.invite;

import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomInvite;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.interfaces.ICreate;
import com.dienxoaychieu.chat.core.repositories.RoomInviteRepository;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.modules.user.dtos.room.invite.RoomInviteCreateRequest;
import com.dienxoaychieu.chat.modules.user.dtos.room.invite.RoomInviteResponse;
import com.dienxoaychieu.chat.modules.user.mappers.RoomInviteMapper;
import com.dienxoaychieu.chat.modules.user.validators.RoomInviteValidator;
import com.dienxoaychieu.chat.modules.user.validators.RoomLockValidator;
import com.dienxoaychieu.chat.modules.user.validators.RoomMemberValidator;
import java.security.SecureRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Tạo mã/link mời tham gia phòng chat nhóm
@Service("roomInviteCreateService")
@RequiredArgsConstructor
public class RoomInviteCreateService implements ICreate<RoomInviteResponse, RoomInviteCreateRequest> {

    private static final String INVITE_CODE_CHARSET = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final int INVITE_CODE_LENGTH = 10;

    private final RoomInviteRepository roomInviteRepository;
    private final BaseRoomService baseRoomService;
    private final BaseUserService baseUserService;
    private final RoomMemberValidator roomMemberValidator;
    private final RoomInviteMapper roomInviteMapper;
    private final SecureRandom secureRandom;
    private final RoomLockValidator roomLockValidator;
    private final RoomInviteValidator roomInviteValidator;

    // Tạo mới mã mời công khai (Public Invite Link) cho phòng chat nhóm kèm thời hạn và giới hạn lượt dùng
    @Override
    @Transactional
    public RoomInviteResponse create(RoomInviteCreateRequest request) {
        roomInviteValidator.validateCreateRequest(request);

        User currentUser = baseUserService.getCurrentUser();
        Room room = baseRoomService.findEntityById(request.getRoomId());

        roomLockValidator.validate(room);
        roomMemberValidator.validateGroupAdmin(
                room, currentUser.getId(), "Chỉ quản trị viên (ADMIN) mới có quyền tạo link mời tham gia nhóm."
        );

        RoomInvite invite = RoomInvite.builder()
                .room(room)
                .createdBy(currentUser)
                .code(generateUniqueInviteCode())
                .expiresAt(request.getExpiresAt())
                .maxUses(request.getMaxUses())
                .build();

        RoomInvite savedInvite = roomInviteRepository.save(invite);
        return roomInviteMapper.toRoomInviteResponse(savedInvite);
    }

    // Sinh mã mời ngẫu nhiên duy nhất không trùng lặp trong cơ sở dữ liệu
    private String generateUniqueInviteCode() {
        String code;
        do {
            StringBuilder builder = new StringBuilder(INVITE_CODE_LENGTH);
            for (int i = 0; i < INVITE_CODE_LENGTH; i++) {
                builder.append(INVITE_CODE_CHARSET.charAt(secureRandom.nextInt(INVITE_CODE_CHARSET.length())));
            }
            code = builder.toString();
        } while (roomInviteRepository.existsByCode(code));
        return code;
    }
}
