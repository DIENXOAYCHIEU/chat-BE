package com.dienxoaychieu.chat.interfaces;

import com.dienxoaychieu.chat.dtos.admin.dashboard.DashboardOverviewResponse;
import com.dienxoaychieu.chat.dtos.admin.dashboard.GrowthStatResponse;
import com.dienxoaychieu.chat.dtos.admin.dashboard.StorageStatResponse;
import java.time.LocalDate;
import java.util.List;

public interface IQueryAdminDashboard {

    DashboardOverviewResponse getOverview();

    List<GrowthStatResponse> getGrowthStats(LocalDate fromDate, LocalDate toDate, String groupBy);

    StorageStatResponse getStorageStats();
}