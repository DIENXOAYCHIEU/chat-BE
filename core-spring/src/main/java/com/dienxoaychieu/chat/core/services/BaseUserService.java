package com.dienxoaychieu.chat.core.services;

import com.dienxoaychieu.chat.common.constants.AppConstants;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.DuplicateResourceException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.exceptions.ResourceNotFoundException;
import com.dienxoaychieu.chat.core.interfaces.IBaseUserService;
import com.dienxoaychieu.chat.core.repositories.UserRepository;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service("baseUserService")
@RequiredArgsConstructor
public class BaseUserService implements IBaseUserService {

    private final UserRepository userRepository;

    @Override
    public void existsByUsername(String username) {
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Tên đăng nhập đã tồn tại, hãy dùng tên khác");
        }
    }

    @Override
    public void existsByEmail(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email đã tồn tại, hãy dùng email khác");
        }
    }

    @Override
    public void existsByPhone(String phone) {
        if (userRepository.existsByPhone(phone)) {
            throw new DuplicateResourceException("Số điện thoại đã tồn tại, hãy dùng số khác");
        }
    }

    @Override
    public User findById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));
    }

    @Override
    public User findRawById(Long userId) {
        return userRepository.findRawById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + userId));
    }

    @Override
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với email: " + email));
    }

    @Override
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng: " + username));
    }

    @Override
    public User findByPhone(String phone) {
        return userRepository.findByPhone(phone)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với SĐT: " + phone));
    }

    @Override
    public User findByName(String name) {
        return userRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với tên: " + name));
    }

    @Override
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new ResourceNotFoundException("Người dùng chưa đăng nhập");
        }
        return findByUsername(authentication.getName());
    }

    @Override
    public List<User> findAllByIds(Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        Set<Long> uniqueIds = new HashSet<>(ids);
        List<User> users = userRepository.findAllById(uniqueIds);
        if (users.size() != uniqueIds.size()) {
            throw new ResourceNotFoundException("Một hoặc nhiều người dùng không tồn tại trong hệ thống.");
        }
        return users;
    }

    @Override
    @Transactional
    public void validateAndAutoUnlockIfExpired(User user) {
        if (user == null || !user.isLocked()) {
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        // Tự động mở khóa nếu đã qua thời điểm lockedUntil
        if (user.getLockedUntil() != null && user.getLockedUntil().isBefore(now)) {
            user.setLocked(false);
            user.setLockedUntil(null);
            user.setLockReason(null);
            userRepository.save(user);
            return;
        }

        String reason = (user.getLockReason() != null && !user.getLockReason().isBlank())
                ? user.getLockReason()
                : "Vi phạm tiêu chuẩn cộng đồng";

        String durationInfo = (user.getLockedUntil() != null)
                ? " đến " + user.getLockedUntil().format(AppConstants.LOCK_TIME_FORMATTER)
                : " vĩnh viễn";

        throw new ForbiddenException("Tài khoản của bạn đã bị khóa" + durationInfo + ". Lý do: " + reason);
    }

    @Override
    public void revokeRefreshToken(User user) {
        user.setRefreshToken(null);
        user.setRefreshTokenExpiry(null);
    }
}
