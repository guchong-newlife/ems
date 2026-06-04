package com.ems.entity.mybatis;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Department entity (MySQL) - Tree structure via parent_id.
 */
@Data
@TableName("department")
public class Department {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** Department name */
    private String name;

    /** Department code (unique) */
    private String code;

    /** Parent department ID, null for first-level */
    private Long parentId;

    /** Department level: 1=first, 2=second, 3=third */
    private Integer level;

    /** Department head employee ID */
    private Long managerId;

    /** Sort order */
    private Integer sortOrder;

    /** Status: 1=active, 0=inactive */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
