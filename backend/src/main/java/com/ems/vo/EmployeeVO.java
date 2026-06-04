package com.ems.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Employee list item VO (basic info only, for table display).
 */
@Data
public class EmployeeVO {

    private Long id;
    private String employeeNo;
    private String name;
    private String phone;
    private String email;
    private String jobLevel;
    private Long departmentId;
    private String departmentName;
    private String city;
    private Integer status;
    private String statusLabel;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
