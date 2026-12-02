package com.dienxoaychieu.chat.core.interfaces;

import com.dienxoaychieu.chat.core.entities.User;
import java.util.Collection;
import java.util.List;

public interface IBaseUserService {
    void existsByUsername(String username);

    void existsByEmail(String email);

    void existsByPhone(String phone);

    User findById(Long userId);

    User findRawById(Long userId);

    User findByEmail(String email);

    User findByUsername(String username);

    User findByPhone(String phone);

    User findByName(String name);

    User getCurrentUser();

    List<User> findAllByIds(Collection<Long> ids);

    void validateAndAutoUnlockIfExpired(User user);

    void revokeRefreshToken(User user);
}
