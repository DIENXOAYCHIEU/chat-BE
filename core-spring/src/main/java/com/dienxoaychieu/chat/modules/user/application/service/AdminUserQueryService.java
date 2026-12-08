package com.dienxoaychieu.chat.modules.user.application.service;

import com.dienxoaychieu.chat.modules.message.domain.repository.MessageRepository;
import com.dienxoaychieu.chat.modules.moderation.domain.repository.ModerationAlertRepository;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.modules.room.domain.enums.MemberStatusEnum;
import com.dienxoaychieu.chat.modules.room.domain.repository.RoomDetailRepository;
import com.dienxoaychieu.chat.modules.user.api.mapper.AdminUserMapper;
import com.dienxoaychieu.chat.modules.user.api.dto.response.AdminUserDetailResponse;
import com.dienxoaychieu.chat.modules.user.api.dto.request.AdminUserFilterRequest;
import com.dienxoaychieu.chat.modules.user.api.dto.response.AdminUserResponse;
import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Truy vấn danh sách lọc và thông tin chi tiết người dùng cho Admin
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminUserQueryService {

    private final UserRepository userRepository;
    private final UserQueryService baseUserService;
    private final RoomDetailRepository roomDetailRepository;
    private final MessageRepository messageRepository;
    private final ModerationAlertRepository moderationAlertRepository;
    private final AdminUserMapper adminUserMapper;

    private static final Map<String, String> SORT_COLUMN_MAP = Map.of(
            "id", "id",
            "username", "username",
            "name", "name",
            "email", "email",
            "createdAt", "created_at",
            "lastActiveAt", "last_active_at"
    );

    // Lọc danh sách người dùng cho Admin theo từ khóa, vai trò, trạng thái xác thực, khóa và xóa mềm
    public Page<AdminUserResponse> getUsers(AdminUserFilterRequest filter, Pageable pageable) {
        Pageable nativePageable = mapToNativePageable(pageable);
        String roleStr = (filter != null && filter.role() != null) ? filter.role().name() : null;
        String keyword = (filter != null) ? filter.keyword() : null;
        Boolean isVerified = (filter != null) ? filter.isVerified() : null;
        Boolean isLocked = (filter != null) ? filter.isLocked() : null;
        Boolean isDeleted = (filter != null) ? filter.isDeleted() : null;

        Page<User> userPage = userRepository.adminFilterUsers(
                keyword, roleStr, isVerified, isLocked, isDeleted, nativePageable
        );
        return adminUserMapper.toAdminUserResponsePage(userPage);
    }

    // Lấy thông tin chi tiết một người dùng (kèm tổng số phòng tham gia, tin nhắn đã gửi và số lần vi phạm)
    public AdminUserDetailResponse getUserDetail(Long userId) {
        User user = baseUserService.findRawById(userId);

        long totalRooms = roomDetailRepository.countByUserIdAndStatus(userId, MemberStatusEnum.APPROVED);
        long totalMessages = messageRepository.countBySenderId(userId);
        long violationCount = moderationAlertRepository.countByOffenderIdAndStatus(
                userId, ModerationStatusEnum.CONFIRMED
        );

        return adminUserMapper.toAdminUserDetailResponse(user, totalRooms, totalMessages, violationCount);
    }

    // Ánh xạ tên thuộc tính Sort từ camelCase sang tên cột snake_case trong DB
    private Pageable mapToNativePageable(Pageable pageable) {
        if (pageable.getSort().isUnsorted()) {
            return PageRequest.of(
                    pageable.getPageNumber(),
                    pageable.getPageSize(),
                    Sort.by(Sort.Direction.DESC, "created_at")
            );
        }
        Sort mappedSort = Sort.by(
                pageable.getSort().stream()
                        .map(order -> new Sort.Order(
                                order.getDirection(),
                                SORT_COLUMN_MAP.getOrDefault(order.getProperty(), "created_at")
                        ))
                        .toList()
        );
        return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(), mappedSort);
    }
}
