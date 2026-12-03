package com.dienxoaychieu.chat.core.services;

import com.dienxoaychieu.chat.common.constants.AppConstants;
import com.dienxoaychieu.chat.core.entities.User;
import com.dienxoaychieu.chat.core.exceptions.DuplicateResourceException;
import com.dienxoaychieu.chat.core.exceptions.ForbiddenException;
import com.dienxoaychieu.chat.core.exceptions.InvalidCredentialsException;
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

    // Kiểm tra tên đăng nhập đã tồn tại chưa (ném lỗi 409 nếu trùng)
    @Override
    @Transactional(readOnly = true)
    public void existsByUsername(String username) {
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Tên đăng nhập đã tồn tại, hãy dùng tên khác");
        }
    }

    // Kiểm tra email đã tồn tại chưa (ném lỗi 409 nếu trùng)
    @Override
    @Transactional(readOnly = true)
    public void existsByEmail(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email đã tồn tại, hãy dùng email khác");
        }
    }

    // Tìm người dùng đang hoạt động theo ID (ném lỗi 404 nếu không tìm thấy)
    @Override
    @Transactional(readOnly = true)
    public User findById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));
    }

    // Tìm người dùng theo ID bao gồm cả bản ghi đã xóa mềm (dùng cho Admin/khôi phục tài khoản)
    @Override
    @Transactional(readOnly = true)
    public User findRawById(Long userId) {
        return userRepository.findRawById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + userId));
    }

    // Tìm người dùng theo địa chỉ email
    @Override
    @Transactional(readOnly = true)
    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với email: " + email));
    }

    // Tìm người dùng theo tên đăng nhập (username)
    @Override
    @Transactional(readOnly = true)
    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng: " + username));
    }

    // Tìm người dùng theo tên hiển thị (name)
    @Override
    @Transactional(readOnly = true)
    public User findByName(String name) {
        return userRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với tên: " + name));
    }

    // Lấy thực thể User của người dùng đang đăng nhập từ SecurityContext
    @Override
    @Transactional(readOnly = true)
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new InvalidCredentialsException("Người dùng chưa đăng nhập hoặc phiên đăng nhập đã hết hạn");
        }
        return findByUsername(authentication.getName());
    }

    // Lấy danh sách thực thể User theo tập hợp ID (ném lỗi 404 nếu thiếu bất kỳ user nào)
    @Override
    @Transactional(readOnly = true)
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

    // Kiểm tra trạng thái khóa tài khoản và tự động mở khóa nếu đã hết thời hạn phạt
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

    // Thu hồi (xóa) refresh token hiện tại của người dùng khi đăng xuất hoặc đổi mật khẩu
    @Override
    @Transactional
    public void revokeRefreshToken(User user) {
        user.setRefreshToken(null);
        user.setRefreshTokenExpiry(null);
        userRepository.save(user);
    }
}
