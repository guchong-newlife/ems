package com.ems.entity.mongo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Performance review document (MongoDB).
 * Stores quarterly and yearly performance evaluations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "performance_review")
@CompoundIndex(def = "{'employee_id': 1, 'period': 1}", unique = true, name = "idx_employee_period")
public class PerformanceReview {

    @Id
    private String id;

    @Indexed
    @Field("employee_id")
    private Long employeeId;

    @Field("employee_name")
    private String employeeName;

    @Indexed
    @Field("department_id")
    private Long departmentId;

    @Field("department_name")
    private String departmentName;

    /** Period identifier: 2024Q1, 2024Q2, 2024Y, etc. */
    @Indexed
    private String period;

    /** Review type: QUARTERLY or YEARLY */
    @Indexed
    private String type;

    /** Score 0-100 */
    private Double score;

    /** Grade: S, A, B, C, D */
    @Indexed
    private String grade;

    /** Reviewer comment */
    private String comment;

    /** Reviewer name */
    private String reviewer;

    @Field("review_date")
    private LocalDate reviewDate;

    @CreatedDate
    @Field("create_time")
    private LocalDateTime createTime;

    @LastModifiedDate
    @Field("update_time")
    private LocalDateTime updateTime;
}
