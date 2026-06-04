package com.ems.service.impl;

import com.ems.entity.mongo.EmployeeDetail;
import com.ems.entity.mongo.PerformanceReview;
import com.ems.mapper.DepartmentMapper;
import com.ems.mapper.EmployeeMapper;
import com.ems.repository.EmployeeDetailRepo;
import com.ems.repository.PerformanceReviewRepo;
import com.ems.service.DashboardService;
import com.ems.vo.DashboardVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final EmployeeMapper employeeMapper;
    private final DepartmentMapper departmentMapper;
    private final EmployeeDetailRepo detailRepo;
    private final PerformanceReviewRepo performanceRepo;
    private final MongoTemplate mongoTemplate;

    @Override
    public DashboardVO.Summary getSummary() {
        long employeeCount = employeeMapper.selectCount(null);
        long deptCount = departmentMapper.selectCount(null);
        double avgScore = 0;
        double avgSalary = 0;

        Aggregation agg = Aggregation.newAggregation(
                Aggregation.group().avg("salary").as("avgSalary"));
        var salaryResult = mongoTemplate.aggregate(agg, "employee_detail", Map.class).getUniqueMappedResult();
        if (salaryResult != null && salaryResult.get("avgSalary") != null) {
            avgSalary = ((Number) salaryResult.get("avgSalary")).doubleValue();
        }

        var perfAgg = Aggregation.newAggregation(
                Aggregation.group().avg("score").as("avgScore"));
        var perfResult = mongoTemplate.aggregate(perfAgg, "performance_review", Map.class).getUniqueMappedResult();
        if (perfResult != null && perfResult.get("avgScore") != null) {
            avgScore = ((Number) perfResult.get("avgScore")).doubleValue();
        }

        DashboardVO.Summary summary = new DashboardVO.Summary();
        summary.setDepartmentCount(deptCount);
        summary.setEmployeeCount(employeeCount);
        summary.setAvgSalary(Math.round(avgSalary * 100.0) / 100.0);
        summary.setAvgPerformanceScore(Math.round(avgScore * 10.0) / 10.0);
        summary.setActiveEmployeeCount(employeeMapper.selectCount(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<com.ems.entity.mybatis.Employee>()
                        .eq(com.ems.entity.mybatis.Employee::getStatus, 1)));
        return summary;
    }

    @Override
    public List<DashboardVO.DepartmentDistribution> getDepartmentDistribution() {
        var employees = employeeMapper.selectList(null);
        var deptMap = departmentMapper.selectList(null).stream()
                .collect(Collectors.toMap(d -> d.getId(), d -> d));

        return employees.stream()
                .collect(Collectors.groupingBy(e -> e.getDepartmentId(), Collectors.counting()))
                .entrySet().stream()
                .map(entry -> {
                    var item = new DashboardVO.DepartmentDistribution();
                    var dept = deptMap.get(entry.getKey());
                    item.setDeptName(dept != null ? dept.getName() : "未知部门");
                    item.setLevel(dept != null ? dept.getLevel() : 0);
                    item.setEmployeeCount(entry.getValue());
                    return item;
                })
                .sorted((a, b) -> Long.compare(b.getEmployeeCount(), a.getEmployeeCount()))
                .limit(20)
                .collect(Collectors.toList());
    }

    @Override
    public List<DashboardVO.DistributionItem> getAgeDistribution() {
        List<EmployeeDetail> details = detailRepo.findAll();
        long total = details.size();
        if (total == 0) return List.of();

        Map<String, Long> buckets = new LinkedHashMap<>();
        buckets.put("25岁以下", 0L);
        buckets.put("25-30岁", 0L);
        buckets.put("30-35岁", 0L);
        buckets.put("35-40岁", 0L);
        buckets.put("40岁以上", 0L);

        for (EmployeeDetail d : details) {
            if (d.getAge() == null) continue;
            int age = d.getAge();
            if (age < 25) buckets.merge("25岁以下", 1L, Long::sum);
            else if (age < 30) buckets.merge("25-30岁", 1L, Long::sum);
            else if (age < 35) buckets.merge("30-35岁", 1L, Long::sum);
            else if (age < 40) buckets.merge("35-40岁", 1L, Long::sum);
            else buckets.merge("40岁以上", 1L, Long::sum);
        }

        return buckets.entrySet().stream()
                .map(e -> new DashboardVO.DistributionItem(e.getKey(), e.getValue(),
                        Math.round(e.getValue() * 10000.0 / total) / 100.0))
                .collect(Collectors.toList());
    }

    @Override
    public List<DashboardVO.DistributionItem> getCityDistribution() {
        var employees = employeeMapper.selectList(null);
        long total = employees.size();
        if (total == 0) return List.of();

        return employees.stream()
                .collect(Collectors.groupingBy(e -> e.getCity() != null ? e.getCity() : "未知", Collectors.counting()))
                .entrySet().stream()
                .map(e -> new DashboardVO.DistributionItem(e.getKey(), e.getValue(),
                        Math.round(e.getValue() * 10000.0 / total) / 100.0))
                .sorted((a, b) -> Long.compare(b.getCount(), a.getCount()))
                .collect(Collectors.toList());
    }

    @Override
    public List<DashboardVO.DistributionItem> getPerformanceDistribution() {
        var reviews = performanceRepo.findAll();
        long total = reviews.size();
        if (total == 0) return List.of();

        Map<String, Long> grades = new LinkedHashMap<>();
        grades.put("S", 0L);
        grades.put("A", 0L);
        grades.put("B", 0L);
        grades.put("C", 0L);
        grades.put("D", 0L);

        for (PerformanceReview r : reviews) {
            grades.merge(r.getGrade(), 1L, Long::sum);
        }

        return grades.entrySet().stream()
                .map(e -> new DashboardVO.DistributionItem(e.getKey(), e.getValue(),
                        Math.round(e.getValue() * 10000.0 / total) / 100.0))
                .collect(Collectors.toList());
    }

    @Override
    public List<DashboardVO.SalaryDistribution> getSalaryDistribution() {
        Aggregation agg = Aggregation.newAggregation(
                Aggregation.bucketAuto("salary", 6)
                        .andOutput("count").count().as("count"));

        var results = mongoTemplate.aggregate(agg, "employee_detail", Map.class).getMappedResults();

        return results.stream().map(r -> {
            var item = new DashboardVO.SalaryDistribution();
            Object min = ((Map) r.get("_id")).get("min");
            Object max = ((Map) r.get("_id")).get("max");
            long minVal = min instanceof Number ? ((Number) min).longValue() : 0;
            long maxVal = max instanceof Number ? ((Number) max).longValue() : 0;
            item.setRange((minVal / 1000) + "k-" + (maxVal / 1000) + "k");
            item.setCount(((Number) r.get("count")).longValue());
            return item;
        }).collect(Collectors.toList());
    }

    @Override
    public List<DashboardVO.PerformanceTrend> getPerformanceTrend() {
        Aggregation agg = Aggregation.newAggregation(
                Aggregation.group("period")
                        .avg("score").as("avgScore")
                        .push(Map.of("grade", "$grade")).as("grades"),
                Aggregation.sort(Sort.Direction.ASC, "_id"));

        var results = mongoTemplate.aggregate(agg, "performance_review", Map.class).getMappedResults();

        return results.stream().map(r -> {
            var trend = new DashboardVO.PerformanceTrend();
            trend.setPeriod((String) r.get("_id"));
            trend.setAvgScore(Math.round(((Number) r.get("avgScore")).doubleValue() * 10.0) / 10.0);
            List<Map> gradeList = (List<Map>) r.get("grades");
            trend.setSCount(gradeList.stream().filter(g -> "S".equals(g.get("grade"))).count());
            trend.setACount(gradeList.stream().filter(g -> "A".equals(g.get("grade"))).count());
            trend.setBCount(gradeList.stream().filter(g -> "B".equals(g.get("grade"))).count());
            trend.setCCount(gradeList.stream().filter(g -> "C".equals(g.get("grade"))).count());
            trend.setDCount(gradeList.stream().filter(g -> "D".equals(g.get("grade"))).count());
            return trend;
        }).collect(Collectors.toList());
    }

    @Override
    public void clearCache() {
        log.info("Dashboard cache cleared");
    }
}
