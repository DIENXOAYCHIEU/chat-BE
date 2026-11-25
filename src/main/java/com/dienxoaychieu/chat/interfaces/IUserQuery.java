package com.dienxoaychieu.chat.interfaces;

import com.dienxoaychieu.chat.entities.User;

public interface IUserQuery {
    void existsByUsername(String username);
    void existsByEmail(String email);
    void existsByPhone(String phone);
    User findByEmail(String email);
    User findByUsername(String username);
    User findByPhone(String phone);
    User getCurrentUser();
}
