package az.examapp.modules.dashboard.service;

import az.examapp.modules.dashboard.dto.response.DashboardStatsResponse;

public interface DashboardService {
    DashboardStatsResponse getStats();
}
