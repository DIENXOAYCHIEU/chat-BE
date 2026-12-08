package com.dienxoaychieu.chat.modules.moderation.domain.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.dienxoaychieu.chat.modules.moderation.domain.entity.BannedWord;

@Repository
public interface BannedWordRepository extends JpaRepository<BannedWord, Long> {

    @Query(
        value = """
            SELECT b FROM BannedWord b
            LEFT JOIN FETCH b.createdBy
            WHERE (:keyword IS NULL OR :keyword = '' OR LOWER(b.keyword) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY b.createdAt DESC
        """,
        countQuery = """
            SELECT COUNT(b) FROM BannedWord b
            WHERE (:keyword IS NULL OR :keyword = '' OR LOWER(b.keyword) LIKE LOWER(CONCAT('%', :keyword, '%')))
        """
    )
    Page<BannedWord> searchBannedWords(@Param("keyword") String keyword, Pageable pageable);

    boolean existsByKeywordIgnoreCase(String keyword);

    List<BannedWord> findAllByAutoBlockTrue();

    // Dùng nativeQuery để kiểm tra cả bản ghi đã xóa mềm (deleted_at IS NOT NULL) khi Admin thêm lại từ khóa cũ
    @Query(value = "SELECT * FROM banned_words WHERE LOWER(keyword) = LOWER(:keyword) LIMIT 1", nativeQuery = true)
    Optional<BannedWord> findRawByKeyword(@Param("keyword") String keyword);
}
