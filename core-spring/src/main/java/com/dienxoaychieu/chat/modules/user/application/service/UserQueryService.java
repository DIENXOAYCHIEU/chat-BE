package com.dienxoaychieu.chat.modules.user.application.service;

import com.dienxoaychieu.chat.modules.user.domain.entity.User;
import com.dienxoaychieu.chat.modules.user.domain.repository.UserRepository;
import com.dienxoaychieu.chat.common.exception.DuplicateResourceException;
import com.dienxoaychieu.chat.common.exception.InvalidCredentialsException;
import com.dienxoaychieu.chat.common.exception.ResourceNotFoundException;
import com.dienxoaychieu.chat.infrastructure.security.SecurityContextHelper;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// Dịch vụ truy vấn chỉ đọc cho thực thể User dùng chung giữa các module (Composition)
@Service("userQueryService")
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UserQueryService {

    private final UserRepository userRepository;

    public void existsByUsername(String username) {
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("Tên đăng nhập đã tồn tại, hãy dùng tên khác");
        }
    }

    public void existsByEmail(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException("Email đã tồn tại, hãy dùng email khác");
        }
    }

    public User findById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng"));
    }

    public User findRawById(Long userId) {
        return userRepository.findRawById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với ID: " + userId));
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với email: " + email));
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng: " + username));
    }

    public User findByName(String name) {
        return userRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy người dùng với tên: " + name));
    }

    public User getCurrentUser() {
        String username = SecurityContextHelper.getAuthenticatedUsername()
                .orElseThrow(() -> new InvalidCredentialsException(
                        "Người dùng chưa đăng nhập hoặc phiên đăng nhập đã hết hạn"
                ));
        return findByUsername(username);
    }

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
}
