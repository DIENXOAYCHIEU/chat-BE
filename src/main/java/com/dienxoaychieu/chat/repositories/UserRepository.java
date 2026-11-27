package com.dienxoaychieu.chat.repositories;

import com.dienxoaychieu.chat.entities.User;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    boolean existsByEmail(String email);
    boolean existsByPhone(String phone);
    boolean existsByUsername(String username);

    Optional<User> findByEmail(String email);
    Optional<User> findByUsername(String username);
    Optional<User> findByPhone(String phone);
    Optional<User> findByName(String name);

    // 1. Tìm kiếm người dùng theo từ khóa (name, username, email, phone) có phân trang
    @Query("""
        SELECT u
        FROM User u
        WHERE u.deletedAt IS NULL
          AND (
            :keyword IS NULL OR :keyword = ''
            OR LOWER(u.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR u.phone LIKE CONCAT('%', :keyword, '%')
          )
        ORDER BY u.name ASC
        """)
    Page<User> searchUsers(
        @Param("keyword") String keyword,
        Pageable pageable
    );

    // 2. Tìm kiếm người dùng nhưng loại trừ chính mình (dùng cho tìm bạn bè / thêm vào nhóm)
    @Query("""
        SELECT u
        FROM User u
        WHERE u.deletedAt IS NULL
          AND u.id <> :currentUserId
          AND (
            :keyword IS NULL OR :keyword = ''
            OR LOWER(u.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
            OR u.phone LIKE CONCAT('%', :keyword, '%')
          )
        ORDER BY u.name ASC
        """)
    Page<User> searchUsersExcludeSelf(
        @Param("keyword") String keyword,
        @Param("currentUserId") Long currentUserId,
        Pageable pageable
    );
}
