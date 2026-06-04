package com.ems.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * Department create/update DTO.
 */
@Data
public class DepartmentDTO {

    @NotBlank(message = "部门名称不能为空")
    private String name;

    @NotBlank(message = "部门编码不能为空")
    private String code;

    private Long parentId;

    @NotNull(message = "部门级别不能为空")
    private Integer level;

    private Long managerId;

    private Integer sortOrder = 0;
}
