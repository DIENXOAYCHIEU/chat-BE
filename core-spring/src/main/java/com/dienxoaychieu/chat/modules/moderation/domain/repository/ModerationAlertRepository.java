package com.dienxoaychieu.chat.modules.moderation.domain.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationStatusEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ModerationTargetTypeEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.enums.ViolationCategoryEnum;
import com.dienxoaychieu.chat.modules.moderation.domain.entity.ModerationAlert;

@Repository
public interface ModerationAlertRepository extends JpaRepository<ModerationAlert, Long> {

    boolean existsByAiIdempotencyKey(String aiIdempotencyKey);

    // Lọc danh sách cảnh báo vi phạm theo trạng thái, loại đối tượng, danh mục (kèm thông tin người vi phạm, phòng, admin duyệt)
    @Query(
        value = """
            SELECT a FROM ModerationAlert a
            LEFT JOIN FETCH a.offender
            LEFT JOIN FETCH a.room
            LEFT JOIN FETCH a.reviewedByAdmin
            WHERE (:status IS NULL OR a.status = :status)
              AND (:targetType IS NULL OR a.targetType = :targetType)
              AND (:category IS NULL OR a.category = :category)
            ORDER BY a.createdAt DESC
        """,
        countQuery = """
            SELECT COUNT(a) FROM ModerationAlert a
            WHERE (:status IS NULL OR a.status = :status)
              AND (:targetType IS NULL OR a.targetType = :targetType)
              AND (:category IS NULL OR a.category = :category)
        """
    )
    Page<ModerationAlert> filterAlerts(
            @Param("status") ModerationStatusEnum status,
            @Param("targetType") ModerationTargetTypeEnum targetType,
            @Param("category") ViolationCategoryEnum category,
            Pageable pageable
    );

    // Đếm tổng số cảnh báo theo trạng thái xử lý (VD: PENDING, APPROVED...)
    long countByStatus(ModerationStatusEnum status);

    // Đếm số lần vi phạm của một người dùng theo trạng thái cụ thể (phục vụ xét mức độ tái phạm)
    long countByOffenderIdAndStatus(Long offenderUserId, ModerationStatusEnum status);

    // Kiểm tra người dùng đã gửi báo cáo đang chờ xử lý cho cùng một đối tượng hay chưa
    boolean existsByReportedByIdAndTargetTypeAndTargetIdAndStatus(
            Long reportedByUserId,
            ModerationTargetTypeEnum targetType,
            Long targetId,
            ModerationStatusEnum status
    );

    // Đếm số cảnh báo đang mở theo phòng chat
    long countByRoomIdAndStatus(Long roomId, ModerationStatusEnum status);
}
