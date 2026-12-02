package com.dienxoaychieu.chat.core.repositories;

import com.dienxoaychieu.chat.common.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.common.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.common.enums.ViolationCategoryEnum;
import com.dienxoaychieu.chat.core.entities.ModerationAlert;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ModerationAlertRepository extends JpaRepository<ModerationAlert, Long> {

    @Query("""
        SELECT a FROM ModerationAlert a
        LEFT JOIN FETCH a.offender
        LEFT JOIN FETCH a.room
        WHERE (:status IS NULL OR a.status = :status)
          AND (:targetType IS NULL OR a.targetType = :targetType)
          AND (:category IS NULL OR a.category = :category)
        ORDER BY a.createdAt DESC
    """)
    Page<ModerationAlert> filterAlerts(
            @Param("status") ModerationStatusEnum status,
            @Param("targetType") ModerationTargetTypeEnum targetType,
            @Param("category") ViolationCategoryEnum category,
            Pageable pageable
    );

    long countByStatus(ModerationStatusEnum status);

    long countByOffenderIdAndStatus(Long offenderUserId, ModerationStatusEnum status);
}