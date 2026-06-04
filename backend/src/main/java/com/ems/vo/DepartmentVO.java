package com.ems.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Department flat VO.
 */
@Data
public class DepartmentVO {

    private Long id;
    private String name;
    private String code;
    private Long parentId;
    private String parentName;
    private Integer level;
    private Long managerId;
    private String managerName;
    private Integer sortOrder;
    private Integer status;
    private Integer employeeCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
