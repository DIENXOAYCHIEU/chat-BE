package com.dienxoaychieu.chat.modules.user.services.room.invite;

import com.dienxoaychieu.chat.modules.user.validators.RoomLockValidator;
import com.dienxoaychieu.chat.core.interfaces.ICreate;
import com.dienxoaychieu.chat.core.entities.Room;
import com.dienxoaychieu.chat.core.entities.RoomInvite;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.BadRequestException;
import com.dienxoaychieu.chat.core.services.room.BaseRoomService;
import com.dienxoaychieu.chat.core.services.user.BaseUserService;
import com.dienxoaychieu.chat.core.repositories.RoomInviteRepository;
import com.dienxoaychieu.chat.modules.user.dtos.room.invite.RoomInviteCreateRequest;
import com.dienxoaychieu.chat.modules.user.dtos.room.invite.RoomInviteResponse;
import com.dienxoaychieu.chat.modules.user.mappers.RoomInviteMapper;
import com.dienxoaychieu.chat.modules.user.helpers.room.RoomMemberManagementHelper;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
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
    private final RoomMemberManagementHelper memberManagementHelper;
    private final RoomInviteMapper roomInviteMapper;
    private final SecureRandom secureRandom;
    private final RoomLockValidator roomLockValidator;

    // Tạo mới mã mời công khai (Public Invite Link) cho phòng chat nhóm kèm thời hạn và giới hạn lượt dùng
    @Override
    @Transactional
    public RoomInviteResponse create(RoomInviteCreateRequest request) {
        if (request == null || request.getRoomId() == null) {
            throw new BadRequestException("ID phòng không được để trống.");
        }

        validateInviteConstraints(request);

        User currentUser = baseUserService.getCurrentUser();
        Room room = baseRoomService.findEntityById(request.getRoomId());

        roomLockValidator.validate(room);
        memberManagementHelper.validateGroupAdmin(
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

    // Kiểm tra tính hợp lệ của thời hạn và giới hạn số lượt sử dụng
    private void validateInviteConstraints(RoomInviteCreateRequest request) {
        if (request.getExpiresAt() != null && !request.getExpiresAt().isAfter(LocalDateTime.now())) {
            throw new BadRequestException("Thời gian hết hạn của link mời phải ở tương lai.");
        }
        if (request.getMaxUses() != null && request.getMaxUses() < 1) {
            throw new BadRequestException("Số lượt sử dụng tối đa phải lớn hơn hoặc bằng 1.");
        }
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
