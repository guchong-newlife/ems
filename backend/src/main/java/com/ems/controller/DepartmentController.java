package com.ems.controller;

import com.ems.aspect.OperationLog;
import com.ems.common.Result;
import com.ems.dto.DepartmentDTO;
import com.ems.service.DepartmentService;
import com.ems.vo.DepartmentTreeVO;
import com.ems.vo.DepartmentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Department management controller.
 */
@Tag(name = "部门管理", description = "部门树查询与CRUD操作")
@RestController
@RequestMapping("/api/departments")
@RequiredArgsConstructor
public class DepartmentController {

    private final DepartmentService departmentService;

    @Operation(summary = "获取部门树", description = "返回所有启用部门的树形结构（含子部门递归）")
    @GetMapping
    public Result<List<DepartmentTreeVO>> getTree() {
        return Result.ok(departmentService.getDepartmentTree());
    }

    @Operation(summary = "获取部门列表", description = "返回所有启用部门的平铺列表（用于下拉选择）")
    @GetMapping("/list")
    public Result<List<DepartmentVO>> getList() {
        return Result.ok(departmentService.getAllDepartments());
    }

    @Operation(summary = "获取部门详情")
    @GetMapping("/{id}")
    public Result<DepartmentVO> getById(
            @Parameter(description = "部门ID") @PathVariable Long id) {
        return Result.ok(departmentService.getDepartmentById(id));
    }

    @Operation(summary = "新增部门")
    @PostMapping
    @OperationLog(operationType = "CREATE", targetType = "DEPARTMENT")
    public Result<DepartmentVO> create(@Valid @RequestBody DepartmentDTO dto) {
        return Result.ok(departmentService.createDepartment(dto));
    }

    @Operation(summary = "修改部门")
    @PutMapping("/{id}")
    @OperationLog(operationType = "UPDATE", targetType = "DEPARTMENT")
    public Result<DepartmentVO> update(
            @Parameter(description = "部门ID") @PathVariable Long id,
            @Valid @RequestBody DepartmentDTO dto) {
        return Result.ok(departmentService.updateDepartment(id, dto));
    }

    @Operation(summary = "删除部门", description = "软删除，部门下有员工或子部门时不可删除")
    @DeleteMapping("/{id}")
    @OperationLog(operationType = "DELETE", targetType = "DEPARTMENT")
    public Result<Void> delete(
            @Parameter(description = "部门ID") @PathVariable Long id) {
        departmentService.deleteDepartment(id);
        return Result.ok();
    }
}
