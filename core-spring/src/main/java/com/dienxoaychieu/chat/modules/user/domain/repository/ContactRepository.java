package com.dienxoaychieu.chat.modules.user.domain.repository;

import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.dienxoaychieu.chat.modules.user.domain.entity.Contact;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {

    // Lấy toàn bộ danh bạ của user (hỗ trợ Sort động từ Pageable)
    @Query(
        value = """
            SELECT c FROM Contact c
            JOIN FETCH c.contactUser u
            WHERE c.owner.id = :ownerId
        """,
        countQuery = """
            SELECT COUNT(c) FROM Contact c
            WHERE c.owner.id = :ownerId
        """
    )
    Page<Contact> findAllByOwner(
        @Param("ownerId") Long ownerId,
        Pageable pageable
    );

    // Lấy danh sách bạn bè yêu thích (không bị chặn)
    @Query(
        value = """
            SELECT c FROM Contact c
            JOIN FETCH c.contactUser u
            WHERE c.owner.id = :ownerId
              AND c.isFriend = true
              AND c.isFavorite = true
              AND c.isBlocked = false
        """,
        countQuery = """
            SELECT COUNT(c) FROM Contact c
            WHERE c.owner.id = :ownerId
              AND c.isFriend = true
              AND c.isFavorite = true
              AND c.isBlocked = false
        """
    )
    Page<Contact> findFavoriteFriends(
        @Param("ownerId") Long ownerId,
        Pageable pageable
    );

    // Lấy danh sách bạn bè chính thức (không bị chặn)
    @Query(
        value = """
            SELECT c FROM Contact c
            JOIN FETCH c.contactUser u
            WHERE c.owner.id = :ownerId
              AND c.isFriend = true
              AND c.isBlocked = false
        """,
        countQuery = """
            SELECT COUNT(c) FROM Contact c
            WHERE c.owner.id = :ownerId
              AND c.isFriend = true
              AND c.isBlocked = false
        """
    )
    Page<Contact> findFriends(
        @Param("ownerId") Long ownerId,
        Pageable pageable
    );

    // Lấy danh sách người dùng đã bị chặn
    @Query(
        value = """
            SELECT c FROM Contact c
            JOIN FETCH c.contactUser u
            WHERE c.owner.id = :ownerId
              AND c.isBlocked = true
        """,
        countQuery = """
            SELECT COUNT(c) FROM Contact c
            WHERE c.owner.id = :ownerId
              AND c.isBlocked = true
        """
    )
    Page<Contact> findBlocked(
        @Param("ownerId") Long ownerId,
        Pageable pageable
    );

    // Tìm 1 liên hệ đang hoạt động giữa 2 user
    @Query("""
        SELECT c FROM Contact c
        JOIN FETCH c.contactUser
        WHERE c.owner.id = :ownerId AND c.contactUser.id = :targetId
    """)
    Optional<Contact> findContact(
        @Param("ownerId") Long ownerId,
        @Param("targetId") Long targetId
    );

    // Tìm 1 liên hệ bất kể đã xóa mềm hay chưa (dùng nativeQuery để vượt qua @SQLRestriction)
    @Query(
        value = "SELECT * FROM contacts WHERE owner_id = :ownerId AND contact_user_id = :targetId LIMIT 1",
        nativeQuery = true
    )
    Optional<Contact> findAnyContact(
        @Param("ownerId") Long ownerId,
        @Param("targetId") Long targetId
    );

    // Kiểm tra hai người dùng có đang chặn nhau một hoặc hai chiều hay không
    @Query("""
        SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END
        FROM Contact c
        WHERE c.isBlocked = true
          AND (
              (c.owner.id = :userId1 AND c.contactUser.id = :userId2)
              OR (c.owner.id = :userId2 AND c.contactUser.id = :userId1)
          )
    """)
    boolean existsBlockedBetween(
        @Param("userId1") Long userId1,
        @Param("userId2") Long userId2
    );

    // Tìm kiếm danh bạ theo tên, username hoặc email
    @Query(
        value = """
            SELECT c FROM Contact c
            JOIN FETCH c.contactUser u
            WHERE c.owner.id = :ownerId
              AND (
                  LOWER(u.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
              )
        """,
        countQuery = """
            SELECT COUNT(c) FROM Contact c
            JOIN c.contactUser u
            WHERE c.owner.id = :ownerId
              AND (
                  LOWER(u.name) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%'))
              )
        """
    )
    Page<Contact> search(
        @Param("ownerId") Long ownerId,
        @Param("keyword") String keyword,
        Pageable pageable
    );
}
