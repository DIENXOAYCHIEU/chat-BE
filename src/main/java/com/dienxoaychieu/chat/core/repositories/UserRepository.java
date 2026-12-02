package com.dienxoaychieu.chat.core.repositories;

import com.dienxoaychieu.chat.core.entities.User;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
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

    // 3. Lọc danh sách user cho Admin (bao gồm cả user đã xóa mềm khi isDeleted = true hoặc null)
    @Query(
        value = """
            SELECT * FROM users u
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(u.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR u.phone LIKE CONCAT('%', :keyword, '%'))
              AND (:role IS NULL OR u.role = :role)
              AND (:isLocked IS NULL OR u.is_locked = :isLocked)
              AND (:isDeleted IS NULL
                   OR (:isDeleted = TRUE AND u.deleted_at IS NOT NULL)
                   OR (:isDeleted = FALSE AND u.deleted_at IS NULL))
        """,
        countQuery = """
            SELECT COUNT(*) FROM users u
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(u.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR u.phone LIKE CONCAT('%', :keyword, '%'))
              AND (:role IS NULL OR u.role = :role)
              AND (:isLocked IS NULL OR u.is_locked = :isLocked)
              AND (:isDeleted IS NULL
                   OR (:isDeleted = TRUE AND u.deleted_at IS NOT NULL)
                   OR (:isDeleted = FALSE AND u.deleted_at IS NULL))
        """,
        nativeQuery = true
    )
    Page<User> adminFilterUsers(
            @Param("keyword") String keyword,
            @Param("role") String role,
            @Param("isLocked") Boolean isLocked,
            @Param("isDeleted") Boolean isDeleted,
            Pageable pageable
    );

    // 4. Tìm user bao gồm cả đã xóa mềm (dùng cho getUserDetail và restoreUser)
    @Query(value = "SELECT * FROM users WHERE id = :userId", nativeQuery = true)
    Optional<User> findRawById(@Param("userId") Long userId);

    // 5. Khôi phục user đã xóa mềm
    @Modifying
    @Query(value = "UPDATE users SET deleted_at = NULL WHERE id = :userId", nativeQuery = true)
    int restoreUserById(@Param("userId") Long userId);

    // 6. Các hàm đếm phục vụ Dashboard
    long countByIsLockedTrue();

    long countByLastActiveAtAfter(LocalDateTime threshold);

    @Query(
        value = "SELECT DATE(created_at) AS statDate, COUNT(*) AS total FROM users WHERE created_at BETWEEN :start AND :end GROUP BY DATE(created_at)",
        nativeQuery = true
    )
    List<Object[]> countNewUsersGroupedByDate(
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end
    );

    // 7. Đếm số user đang hoạt động tại thời điểm gửi thông báo (phục vụ thống kê Broadcast)
    @Query("""
        SELECT COUNT(u)
        FROM User u
        WHERE u.createdAt <= :createdAt
          AND (u.deletedAt IS NULL OR u.deletedAt > :createdAt)
    """)
    long countActiveUsersAt(@Param("createdAt") LocalDateTime createdAt);
}
