package com.ems.entity.mongo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Employee detail document (MongoDB).
 * Contains extended profile, emergency contact, job level history, and current salary.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Document(collection = "employee_detail")
public class EmployeeDetail {

    @Id
    private String id;

    /** FK to MySQL employee.id */
    @Indexed(unique = true)
    @Field("employee_id")
    private Long employeeId;

    /** Age */
    private Integer age;

    /** Gender: 男/女 */
    private String gender;

    /** Marital status: 未婚/已婚/离异/丧偶 */
    @Field("marital_status")
    private String maritalStatus;

    /** Education level: 高中/大专/本科/硕士/博士 */
    private String education;

    /** Graduated school */
    private String school;

    /** Major */
    private String major;

    /** Graduation date */
    @Field("graduation_date")
    private LocalDate graduationDate;

    /** Home address */
    @Field("home_address")
    private String homeAddress;

    /** Emergency contact info */
    @Field("emergency_contact")
    private EmergencyContact emergencyContact;

    /** Work city */
    @Indexed
    private String city;

    /** Entry date */
    @Field("entry_date")
    private LocalDate entryDate;

    /** Job level promotion history */
    @Field("job_level_history")
    private List<JobLevelHistory> jobLevelHistory;

    /** Current base salary (denormalized for fast query) */
    @Indexed
    private Double salary;

    @CreatedDate
    @Field("create_time")
    private LocalDateTime createTime;

    @LastModifiedDate
    @Field("update_time")
    private LocalDateTime updateTime;

    // ---- Inner classes ----

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmergencyContact {
        private String name;
        private String relation;
        private String phone;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class JobLevelHistory {
        private String level;
        @Field("effective_date")
        private LocalDate effectiveDate;
        private String reason;
    }
}
