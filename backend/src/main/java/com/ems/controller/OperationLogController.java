package com.ems.controller;

import com.ems.common.Result;
import com.ems.dto.OperationLogQueryDTO;
import com.ems.service.OperationLogService;
import com.ems.vo.OperationLogVO;
import com.ems.vo.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Operation log query controller.
 * Logs are automatically recorded by OperationLogAspect.
 */
@Tag(name = "操作历史", description = "员工增删改操作日志查询，支持按操作类型、日期范围筛选")
@RestController
@RequestMapping("/api/operation-logs")
@RequiredArgsConstructor
public class OperationLogController {

    private final OperationLogService operationLogService;

    @Operation(summary = "操作日志列表", description = "分页查询操作日志，支持按操作类型/目标类型/日期范围筛选")
    @GetMapping
    public Result<PageResult<OperationLogVO>> list(@Valid OperationLogQueryDTO query) {
        return Result.ok(operationLogService.getOperationLogs(query));
    }
}
