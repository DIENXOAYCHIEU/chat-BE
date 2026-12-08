package com.dienxoaychieu.chat.modules.analytics.api.admin;

import com.dienxoaychieu.chat.modules.analytics.api.dto.response.DashboardOverviewResponse;
import com.dienxoaychieu.chat.modules.analytics.api.dto.response.GrowthStatResponse;
import com.dienxoaychieu.chat.modules.analytics.api.dto.response.StorageStatResponse;
import com.dienxoaychieu.chat.modules.analytics.application.service.DashboardQueryService;
import com.dienxoaychieu.chat.common.web.SuccessResponse;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

// Tiếp nhận API thống kê tổng quan, tăng trưởng và dung lượng lưu trữ cho Admin
@RestController
@RequestMapping("/api/v1/admin/dashboard")
@PreAuthorize("hasAuthority('ADMIN_PANEL_ACCESS')")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final DashboardQueryService dashboardQueryService;

    // 1. Thống kê tổng quan (Tổng user, tổng phòng, tổng tin nhắn, số lượng báo cáo chờ xử lý)
    @GetMapping("/overview")
    public ResponseEntity<SuccessResponse<DashboardOverviewResponse>> getOverview() {
        DashboardOverviewResponse overview = dashboardQueryService.getOverview();
        return ResponseEntity.ok(SuccessResponse.success("Lấy thống kê tổng quan thành công", overview));
    }

    // 2. Thống kê tăng trưởng người dùng & tin nhắn theo khoảng thời gian (vẽ biểu đồ)
    @GetMapping("/growth")
    public ResponseEntity<SuccessResponse<List<GrowthStatResponse>>> getGrowthStats(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fromDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate toDate,
            @RequestParam(defaultValue = "DAY") String groupBy // DAY, WEEK, MONTH
    ) {
        List<GrowthStatResponse> stats = dashboardQueryService.getGrowthStats(fromDate, toDate, groupBy);
        return ResponseEntity.ok(SuccessResponse.success("Lấy dữ liệu tăng trưởng thành công", stats));
    }

    // 3. Thống kê dung lượng lưu trữ (ảnh, video, file đính kèm)
    @GetMapping("/storage")
    public ResponseEntity<SuccessResponse<StorageStatResponse>> getStorageStats() {
        StorageStatResponse storage = dashboardQueryService.getStorageStats();
        return ResponseEntity.ok(SuccessResponse.success("Lấy thống kê lưu trữ thành công", storage));
    }
}
