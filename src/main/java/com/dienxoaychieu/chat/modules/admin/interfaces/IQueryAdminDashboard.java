package com.dienxoaychieu.chat.modules.admin.interfaces;

import com.dienxoaychieu.chat.modules.admin.dtos.dashboard.DashboardOverviewResponse;
import com.dienxoaychieu.chat.modules.admin.dtos.dashboard.GrowthStatResponse;
import com.dienxoaychieu.chat.modules.admin.dtos.dashboard.StorageStatResponse;
import java.time.LocalDate;
import java.util.List;

public interface IQueryAdminDashboard {

    DashboardOverviewResponse getOverview();

    List<GrowthStatResponse> getGrowthStats(LocalDate fromDate, LocalDate toDate, String groupBy);

    StorageStatResponse getStorageStats();
}