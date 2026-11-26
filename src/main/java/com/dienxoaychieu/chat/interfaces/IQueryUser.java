package com.dienxoaychieu.chat.interfaces;

import com.dienxoaychieu.chat.entities.User;

import java.util.Collection;
import java.util.List;

public interface IQueryUser {
    void existsByUsername(String username);
    void existsByEmail(String email);
    void existsByPhone(String phone);
    User findByEmail(String email);
    User findByUsername(String username);
    User findByPhone(String phone);
    User findByName(String name);
    User getCurrentUser();
    List<User> findAllByIds(Collection<Long> ids);
}
