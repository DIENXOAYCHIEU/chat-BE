package com.dienxoaychieu.chat.services.admin.user;

import com.dienxoaychieu.chat.common.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.dtos.admin.user.AdminUserDetailResponse;
import com.dienxoaychieu.chat.dtos.admin.user.AdminUserFilterRequest;
import com.dienxoaychieu.chat.dtos.admin.user.AdminUserResponse;
import com.dienxoaychieu.chat.entities.User;
import com.dienxoaychieu.chat.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.interfaces.IQueryAdminUser;
import com.dienxoaychieu.chat.mappers.admin.AdminUserMapper;
import com.dienxoaychieu.chat.repositories.MessageRepository;
import com.dienxoaychieu.chat.repositories.ModerationAlertRepository;
import com.dienxoaychieu.chat.repositories.RoomDetailRepository;
import com.dienxoaychieu.chat.repositories.UserRepository;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminUserQueryService implements IQueryAdminUser {

    private final UserRepository userRepository;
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

    @Override
    public Page<AdminUserResponse> getUsers(AdminUserFilterRequest filter, Pageable pageable) {
        Pageable nativePageable = mapToNativePageable(pageable);
        String roleStr = (filter != null && filter.role() != null) ? filter.role().name() : null;
        String keyword = (filter != null) ? filter.keyword() : null;
        Boolean isLocked = (filter != null) ? filter.isLocked() : null;
        Boolean isDeleted = (filter != null) ? filter.isDeleted() : null;

        Page<User> userPage = userRepository.adminFilterUsers(
                keyword, roleStr, isLocked, isDeleted, nativePageable
        );
        return adminUserMapper.toAdminUserResponsePage(userPage);
    }

    @Override
    public AdminUserDetailResponse getUserDetail(Long userId) {
        User user = userRepository.findRawById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + userId));

        long totalRooms = roomDetailRepository.countByUserId(userId);
        long totalMessages = messageRepository.countBySenderId(userId);
        long violationCount = moderationAlertRepository.countByOffenderIdAndStatus(
                userId, ModerationStatusEnum.CONFIRMED
        );

        return adminUserMapper.toAdminUserDetailResponse(user, totalRooms, totalMessages, violationCount);
    }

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