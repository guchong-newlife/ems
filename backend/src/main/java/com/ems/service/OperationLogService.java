package com.ems.service;

import com.ems.dto.OperationLogQueryDTO;
import com.ems.vo.OperationLogVO;
import com.ems.vo.PageResult;

/**
 * Operation log service interface.
 */
public interface OperationLogService {

    /**
     * Paginated operation logs with optional filters.
     */
    PageResult<OperationLogVO> getOperationLogs(OperationLogQueryDTO query);
}
