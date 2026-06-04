package com.ems.entity.mybatis;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Employee basic info entity (MySQL).
 */
@Data
@TableName("employee")
public class Employee {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** Employee number (unique, e.g. EMP20240001) */
    private String employeeNo;

    /** Employee name */
    private String name;

    /** Phone number */
    private String phone;

    /** Email address */
    private String email;

    /** Job level: P3-P12 */
    private String jobLevel;

    /** Department ID */
    private Long departmentId;

    /** Work city */
    private String city;

    /** Status: 1=Active, 2=Resigned, 3=Suspended */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
