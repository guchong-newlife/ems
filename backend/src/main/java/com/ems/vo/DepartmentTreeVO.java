package com.ems.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * Department tree node VO (hierarchical with children).
 */
@Data
public class DepartmentTreeVO {

    private Long id;
    private String name;
    private String code;
    private Long parentId;
    private Integer level;
    private Integer sortOrder;
    private Long managerId;
    private String managerName;
    private Integer employeeCount;
    private List<DepartmentTreeVO> children = new ArrayList<>();
}
