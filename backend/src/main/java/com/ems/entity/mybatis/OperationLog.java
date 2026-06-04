package com.ems.entity.mybatis;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Operation log entity (MySQL).
 * Records all CREATE/UPDATE/DELETE operations on employees and departments.
 */
@Data
@TableName("operation_log")
public class OperationLog {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** Operation type: CREATE, UPDATE, DELETE */
    private String operationType;

    /** Target type: EMPLOYEE, DEPARTMENT */
    private String targetType;

    /** Target entity ID */
    private Long targetId;

    /** Target display name */
    private String targetName;

    /** Human-readable operation description */
    private String description;

    /** JSON snapshot of data before change */
    private String oldData;

    /** JSON snapshot of data after change */
    private String newData;

    /** Operator name */
    private String operator;

    /** Client IP address */
    private String ipAddress;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
