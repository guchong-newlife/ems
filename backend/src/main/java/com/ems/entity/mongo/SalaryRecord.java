package com.ems.entity.mongo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Salary record document (MongoDB).
 * Tracks salary changes over time.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "salary_record")
@CompoundIndex(def = "{'employee_id': 1, 'effective_date': -1}", name = "idx_employee_date")
public class SalaryRecord {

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

    /** Base salary */
    @Field("base_salary")
    private Double baseSalary;

    /** Monthly/quarterly bonus */
    private Double bonus;

    /** Allowances (meal, transport, communication) */
    private Double allowance;

    /** Deductions (social insurance, housing fund) */
    private Double deduction;

    /** Total: base + bonus + allowance - deduction */
    @Field("total_salary")
    private Double totalSalary;

    @Indexed
    @Field("effective_date")
    private LocalDate effectiveDate;

    /** Change type: 调薪, 奖金发放, 入职定薪, 年度调整 */
    @Field("change_type")
    private String changeType;

    /** Change reason */
    @Field("change_reason")
    private String changeReason;

    @CreatedDate
    @Field("create_time")
    private LocalDateTime createTime;
}
