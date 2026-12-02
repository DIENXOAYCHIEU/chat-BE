package com.dienxoaychieu.chat.core.repositories;

import com.dienxoaychieu.chat.core.entities.Contact;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ContactRepository extends JpaRepository<Contact, Long> {

    // Lấy toàn bộ danh bạ của user (sắp xếp tăng dần theo nickname)
    @Query(
        value = """
            SELECT c FROM Contact c
            JOIN FETCH c.contactUser
            WHERE c.owner.id = :ownerId AND c.deletedAt IS NULL
            ORDER BY c.nickname ASC
        """,
        countQuery = """
            SELECT COUNT(c) FROM Contact c
            WHERE c.owner.id = :ownerId AND c.deletedAt IS NULL
        """
    )
    Page<Contact> findAllByOwner(
        @Param("ownerId") Long ownerId,
        Pageable pageable
    );

    // Lấy danh sách bạn bè yêu thích (không bị chặn, sắp xếp tăng dần theo nickname)
    @Query(
        value = """
            SELECT c FROM Contact c
            JOIN FETCH c.contactUser
            WHERE c.owner.id = :ownerId 
              AND c.isFriend = true 
              AND c.isFavorite = true 
              AND c.isBlocked = false 
              AND c.deletedAt IS NULL
            ORDER BY c.nickname ASC
        """,
        countQuery = """
            SELECT COUNT(c) FROM Contact c
            WHERE c.owner.id = :ownerId 
              AND c.isFriend = true 
              AND c.isFavorite = true 
              AND c.isBlocked = false 
              AND c.deletedAt IS NULL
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
            JOIN FETCH c.contactUser
            WHERE c.owner.id = :ownerId AND c.isFriend = true AND c.isBlocked = false AND c.deletedAt IS NULL
            ORDER BY c.nickname ASC
        """,
        countQuery = """
            SELECT COUNT(c) FROM Contact c
            WHERE c.owner.id = :ownerId AND c.isFriend = true AND c.isBlocked = false AND c.deletedAt IS NULL
        """
    )
    Page<Contact> findFriends(
        @Param("ownerId") Long ownerId,
        Pageable pageable
    );

    // Lấy danh sách đã chặn
    @Query(
        value = """
            SELECT c FROM Contact c
            JOIN FETCH c.contactUser
            WHERE c.owner.id = :ownerId AND c.isBlocked = true AND c.deletedAt IS NULL
            ORDER BY c.updatedAt DESC
        """,
        countQuery = """
            SELECT COUNT(c) FROM Contact c
            WHERE c.owner.id = :ownerId AND c.isBlocked = true AND c.deletedAt IS NULL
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
        WHERE c.owner.id = :ownerId AND c.contactUser.id = :targetId AND c.deletedAt IS NULL
    """)
    Optional<Contact> findContact(
        @Param("ownerId") Long ownerId,
        @Param("targetId") Long targetId
    );

    // Tìm 1 liên hệ bất kể đã xóa mềm hay chưa (dùng để khôi phục khi kết bạn lại)
    @Query("""
        SELECT c FROM Contact c
        WHERE c.owner.id = :ownerId AND c.contactUser.id = :targetId
    """)
    Optional<Contact> findAnyContact(
        @Param("ownerId") Long ownerId,
        @Param("targetId") Long targetId
    );

    // Tìm kiếm danh bạ theo nickname, username hoặc SĐT
    @Query(
        value = """
            SELECT c FROM Contact c
            JOIN FETCH c.contactUser u
            WHERE c.owner.id = :ownerId AND c.deletedAt IS NULL
              AND (
                  LOWER(c.nickname) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR u.phone LIKE CONCAT('%', :keyword, '%')
              )
            ORDER BY c.isFavorite DESC, c.nickname ASC
        """,
        countQuery = """
            SELECT COUNT(c) FROM Contact c
            JOIN c.contactUser u
            WHERE c.owner.id = :ownerId AND c.deletedAt IS NULL
              AND (
                  LOWER(c.nickname) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR LOWER(u.username) LIKE LOWER(CONCAT('%', :keyword, '%'))
                  OR u.phone LIKE CONCAT('%', :keyword, '%')
              )
        """
    )
    Page<Contact> search(
        @Param("ownerId") Long ownerId,
        @Param("keyword") String keyword,
        Pageable pageable
    );
}
