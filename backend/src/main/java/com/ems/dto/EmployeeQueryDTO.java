package com.ems.dto;

import com.ems.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Employee list query DTO with filter fields.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class EmployeeQueryDTO extends PageRequest {

    /** Employee name (fuzzy search) */
    private String name;

    /** Department ID filter */
    private Long departmentId;

    /** City filter */
    private String city;

    /** Job level filter */
    private String jobLevel;

    /** Status filter */
    private Integer status;

    /** Employee number */
    private String employeeNo;
}
