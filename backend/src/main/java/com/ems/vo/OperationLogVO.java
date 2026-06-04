package com.ems.vo;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * Operation log display VO.
 */
@Data
public class OperationLogVO {

    private Long id;
    private String operationType;
    private String operationTypeLabel;
    private String targetType;
    private Long targetId;
    private String targetName;
    private String description;
    private String oldData;
    private String newData;
    private String operator;
    private String ipAddress;
    private LocalDateTime createTime;
}
