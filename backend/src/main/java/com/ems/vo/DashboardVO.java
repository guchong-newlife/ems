package com.ems.vo;

import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * Dashboard data aggregation VOs.
 */
@Data
public class DashboardVO {

    // ---- Summary ----
    @Data
    public static class Summary {
        private long departmentCount;
        private long employeeCount;
        private double avgSalary;
        private double avgPerformanceScore;
        private long activeEmployeeCount;
    }

    // ---- Distribution items ----
    @Data
    public static class DistributionItem {
        private String name;
        private long count;
        private double percentage;

        public DistributionItem(String name, long count, double percentage) {
            this.name = name;
            this.count = count;
            this.percentage = percentage;
        }
    }

    @Data
    public static class DepartmentDistribution {
        private String deptName;
        private Integer level;
        private Long employeeCount;
    }

    @Data
    public static class PerformanceTrend {
        private String period;
        private Double avgScore;
        private Long sCount;
        private Long aCount;
        private Long bCount;
        private Long cCount;
        private Long dCount;
    }

    @Data
    public static class SalaryDistribution {
        private String range;
        private Long count;
    }
}
