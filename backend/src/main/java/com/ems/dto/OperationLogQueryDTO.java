package com.ems.dto;

import com.ems.common.PageRequest;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

/**
 * Operation log query DTO with filter fields.
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OperationLogQueryDTO extends PageRequest {

    /** Operation type: CREATE, UPDATE, DELETE */
    private String operationType;

    /** Target type: EMPLOYEE, DEPARTMENT */
    private String targetType;

    /** Employee name (for querying by name) */
    private String targetName;

    /** Start date for create_time */
    private LocalDateTime startDate;

    /** End date for create_time */
    private LocalDateTime endDate;
}
