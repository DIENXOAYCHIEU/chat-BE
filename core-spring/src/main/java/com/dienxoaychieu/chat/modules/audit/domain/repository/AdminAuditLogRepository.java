package com.dienxoaychieu.chat.modules.audit.domain.repository;

import java.time.LocalDateTime;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.dienxoaychieu.chat.modules.audit.domain.enums.AuditActionEnum;
import com.dienxoaychieu.chat.modules.audit.domain.entity.AdminAuditLog;

@Repository
public interface AdminAuditLogRepository extends JpaRepository<AdminAuditLog, Long> {

    // Lọc nhật ký kiểm toán quản trị theo hành động, đối tượng, người thực hiện, từ khóa và thời gian
    @Query(
        value = """
            SELECT l FROM AdminAuditLog l
            WHERE (:actorId IS NULL OR l.actor.id = :actorId)
              AND (:action IS NULL OR l.action = :action)
              AND (:targetType IS NULL OR :targetType = '' OR UPPER(l.targetType) = UPPER(:targetType))
              AND (:fromDate IS NULL OR l.createdAt >= :fromDate)
              AND (:toDate IS NULL OR l.createdAt <= :toDate)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(l.actorUsername) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(l.reason) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(l.details) LIKE LOWER(CONCAT('%', :keyword, '%')))
            ORDER BY l.createdAt DESC
        """,
        countQuery = """
            SELECT COUNT(l) FROM AdminAuditLog l
            WHERE (:actorId IS NULL OR l.actor.id = :actorId)
              AND (:action IS NULL OR l.action = :action)
              AND (:targetType IS NULL OR :targetType = '' OR UPPER(l.targetType) = UPPER(:targetType))
              AND (:fromDate IS NULL OR l.createdAt >= :fromDate)
              AND (:toDate IS NULL OR l.createdAt <= :toDate)
              AND (:keyword IS NULL OR :keyword = ''
                   OR LOWER(l.actorUsername) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(l.reason) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(l.details) LIKE LOWER(CONCAT('%', :keyword, '%')))
        """
    )
    Page<AdminAuditLog> filterAuditLogs(
            @Param("actorId") Long actorId,
            @Param("action") AuditActionEnum action,
            @Param("targetType") String targetType,
            @Param("keyword") String keyword,
            @Param("fromDate") LocalDateTime fromDate,
            @Param("toDate") LocalDateTime toDate,
            Pageable pageable
    );
}
