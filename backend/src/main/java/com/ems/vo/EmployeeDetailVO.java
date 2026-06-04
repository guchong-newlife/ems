package com.ems.vo;

import com.ems.entity.mongo.EmployeeDetail.EmergencyContact;
import com.ems.entity.mongo.EmployeeDetail.JobLevelHistory;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Employee full detail VO (merged from MySQL + MongoDB).
 * Used for employee detail drawer and edit form pre-fill.
 */
@Data
public class EmployeeDetailVO {

    // ---- MySQL Basic Info ----
    private Long id;
    private String employeeNo;
    private String name;
    private String phone;
    private String email;
    private String jobLevel;
    private Long departmentId;
    private String departmentName;
    private String departmentPath;
    private String city;
    private Integer status;
    private String statusLabel;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // ---- MongoDB Detail ----
    private Integer age;
    private String gender;
    private String maritalStatus;
    private String education;
    private String school;
    private String major;
    private LocalDate graduationDate;
    private String homeAddress;
    private EmergencyContact emergencyContact;
    private LocalDate entryDate;
    private List<JobLevelHistory> jobLevelHistory;
    private Double salary;

    // ---- Performance & Salary (recent) ----
    private Object recentPerformance;  // Latest performance review
    private Object recentSalary;       // Latest salary record
}
