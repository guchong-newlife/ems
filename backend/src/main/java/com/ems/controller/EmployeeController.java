package com.ems.controller;

import com.ems.aspect.OperationLog;
import com.ems.common.Result;
import com.ems.dto.EmployeeCreateDTO;
import com.ems.dto.EmployeeQueryDTO;
import com.ems.dto.EmployeeUpdateDTO;
import com.ems.service.EmployeeService;
import com.ems.vo.EmployeeDetailVO;
import com.ems.vo.EmployeeVO;
import com.ems.vo.PageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * Employee management controller.
 * Handles CRUD operations with auto operation logging via AOP.
 */
@Tag(name = "员工管理", description = "员工信息增删改查，包含MySQL基本信息和MongoDB详细信息")
@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    @Operation(summary = "员工列表", description = "分页查询员工基本信息，支持姓名/部门/城市/职级/状态筛选")
    @GetMapping
    public Result<PageResult<EmployeeVO>> list(@Valid EmployeeQueryDTO query) {
        return Result.ok(employeeService.getEmployeeList(query));
    }

    @Operation(summary = "员工详情", description = "获取员工完整信息（MySQL基本信息 + MongoDB详细信息 + 近期绩效与薪资）")
    @GetMapping("/{id}")
    public Result<EmployeeDetailVO> getById(
            @Parameter(description = "员工ID") @PathVariable Long id) {
        return Result.ok(employeeService.getEmployeeDetail(id));
    }

    @Operation(summary = "新增员工", description = "创建员工，同时写入MySQL基本信息表和MongoDB详细信息集合")
    @PostMapping
    @OperationLog(operationType = "CREATE", targetType = "EMPLOYEE")
    public Result<EmployeeDetailVO> create(@Valid @RequestBody EmployeeCreateDTO dto) {
        return Result.ok(employeeService.createEmployee(dto));
    }

    @Operation(summary = "修改员工", description = "更新员工信息，仅更新传入的非空字段。自动记录变更日志。")
    @PutMapping("/{id}")
    @OperationLog(operationType = "UPDATE", targetType = "EMPLOYEE")
    public Result<EmployeeDetailVO> update(
            @Parameter(description = "员工ID") @PathVariable Long id,
            @Valid @RequestBody EmployeeUpdateDTO dto) {
        return Result.ok(employeeService.updateEmployee(id, dto));
    }

    @Operation(summary = "删除员工", description = "软删除员工（状态设为离职），保留数据用于审计")
    @DeleteMapping("/{id}")
    @OperationLog(operationType = "DELETE", targetType = "EMPLOYEE")
    public Result<Void> delete(
            @Parameter(description = "员工ID") @PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return Result.ok();
    }
}
