package com.ems.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

/**
 * Employee update DTO - only fields that should be updatable.
 */
@Data
public class EmployeeUpdateDTO {

    @Size(max = 50, message = "姓名最长50个字符")
    private String name;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Email(message = "邮箱格式不正确")
    private String email;

    private String jobLevel;

    private Long departmentId;

    private String city;

    private Integer status;

    // Detail fields
    @Min(value = 18, message = "年龄不能小于18岁")
    @Max(value = 70, message = "年龄不能大于70岁")
    private Integer age;

    private String gender;
    private String maritalStatus;
    private String education;
    private String school;
    private String major;
    private String homeAddress;

    private String emergencyName;
    private String emergencyRelation;
    private String emergencyPhone;

    @Min(value = 0, message = "薪资不能为负数")
    private Double salary;
}
