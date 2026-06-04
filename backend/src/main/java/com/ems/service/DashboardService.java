package com.ems.service;

import com.ems.vo.DashboardVO;

import java.util.List;

/**
 * Dashboard service interface.
 * Provides aggregated statistics for ECharts visualization.
 */
public interface DashboardService {

    /** Summary statistics */
    DashboardVO.Summary getSummary();

    /** Department employee distribution (for line chart) */
    List<DashboardVO.DepartmentDistribution> getDepartmentDistribution();

    /** Age distribution (for pie chart) */
    List<DashboardVO.DistributionItem> getAgeDistribution();

    /** City distribution (for pie chart) */
    List<DashboardVO.DistributionItem> getCityDistribution();

    /** Performance grade distribution (for pie chart) */
    List<DashboardVO.DistributionItem> getPerformanceDistribution();

    /** Salary range distribution (for pie chart) */
    List<DashboardVO.SalaryDistribution> getSalaryDistribution();

    /** Performance trend over time (for bar chart) */
    List<DashboardVO.PerformanceTrend> getPerformanceTrend();

    /** Clear all dashboard cache */
    void clearCache();
}
