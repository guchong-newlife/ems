package com.ems.repository;

import com.ems.entity.mongo.PerformanceReview;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Performance Review Repository (Spring Data MongoDB)
 */
@Repository
public interface PerformanceReviewRepo extends MongoRepository<PerformanceReview, String> {

    Page<PerformanceReview> findByEmployeeIdOrderByReviewDateDesc(Long employeeId, Pageable pageable);

    List<PerformanceReview> findByDepartmentId(Long departmentId);

    List<PerformanceReview> findByPeriod(String period);

    List<PerformanceReview> findByType(String type);

    long countByGrade(String grade);
}
