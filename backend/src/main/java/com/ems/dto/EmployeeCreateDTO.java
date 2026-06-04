package com.ems.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

/**
 * Employee creation DTO - contains both MySQL basic info and MongoDB detail fields.
 */
@Data
public class EmployeeCreateDTO {

    // ---- MySQL Basic Info ----

    @NotBlank(message = "姓名不能为空")
    @Size(max = 50, message = "姓名最长50个字符")
    private String name;

    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @Email(message = "邮箱格式不正确")
    private String email;

    @NotBlank(message = "职级不能为空")
    private String jobLevel;

    @NotNull(message = "部门不能为空")
    private Long departmentId;

    @NotBlank(message = "入职城市不能为空")
    private String city;

    // ---- MongoDB Detail Info ----

    @Min(value = 18, message = "年龄不能小于18岁")
    @Max(value = 70, message = "年龄不能大于70岁")
    private Integer age;

    private String gender = "男";

    private String maritalStatus = "未婚";

    private String education = "本科";

    private String school;

    private String major;

    private LocalDate graduationDate;

    private String homeAddress;

    // Emergency contact
    private String emergencyName;
    private String emergencyRelation;
    private String emergencyPhone;

    private LocalDate entryDate = LocalDate.now();

    @NotNull(message = "薪资不能为空")
    @Min(value = 0, message = "薪资不能为负数")
    private Double salary;
}
