package com.ems.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ems.common.BusinessException;
import com.ems.dto.DepartmentDTO;
import com.ems.entity.mybatis.Department;
import com.ems.mapper.DepartmentMapper;
import com.ems.mapper.EmployeeMapper;
import com.ems.service.DepartmentService;
import com.ems.vo.DepartmentTreeVO;
import com.ems.vo.DepartmentVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Department service implementation.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class DepartmentServiceImpl implements DepartmentService {

    private final DepartmentMapper departmentMapper;
    private final EmployeeMapper employeeMapper;

    @Override
    public List<DepartmentTreeVO> getDepartmentTree() {
        List<Department> allDepts = departmentMapper.selectList(
                new LambdaQueryWrapper<Department>()
                        .eq(Department::getStatus, 1)
                        .orderByAsc(Department::getSortOrder));

        // Count employees per department
        var empCountMap = getEmployeeCountMap();

        // Build tree from first-level departments
        return allDepts.stream()
                .filter(d -> d.getLevel() == 1)
                .map(d -> buildTreeNode(d, allDepts, empCountMap))
                .collect(Collectors.toList());
    }

    @Override
    public List<DepartmentVO> getAllDepartments() {
        List<Department> depts = departmentMapper.selectList(
                new LambdaQueryWrapper<Department>()
                        .eq(Department::getStatus, 1)
                        .orderByAsc(Department::getSortOrder));
        return depts.stream().map(this::toVO).collect(Collectors.toList());
    }

    @Override
    public DepartmentVO getDepartmentById(Long id) {
        Department dept = departmentMapper.selectById(id);
        if (dept == null) {
            throw new BusinessException(BusinessException.DEPARTMENT_NOT_FOUND, "部门不存在");
        }
        return toVO(dept);
    }

    @Override
    @Transactional
    public DepartmentVO createDepartment(DepartmentDTO dto) {
        Department dept = new Department();
        BeanUtils.copyProperties(dto, dept);
        dept.setStatus(1);
        departmentMapper.insert(dept);
        log.info("Department created: id={}, name={}", dept.getId(), dept.getName());
        return toVO(dept);
    }

    @Override
    @Transactional
    public DepartmentVO updateDepartment(Long id, DepartmentDTO dto) {
        Department dept = departmentMapper.selectById(id);
        if (dept == null) {
            throw new BusinessException(BusinessException.DEPARTMENT_NOT_FOUND, "部门不存在");
        }
        BeanUtils.copyProperties(dto, dept);
        departmentMapper.updateById(dept);
        log.info("Department updated: id={}, name={}", id, dept.getName());
        return toVO(dept);
    }

    @Override
    @Transactional
    public void deleteDepartment(Long id) {
        Department dept = departmentMapper.selectById(id);
        if (dept == null) {
            throw new BusinessException(BusinessException.DEPARTMENT_NOT_FOUND, "部门不存在");
        }
        // Check if department has employees
        Long empCount = employeeMapper.selectCount(
                new LambdaQueryWrapper<com.ems.entity.mybatis.Employee>()
                        .eq(com.ems.entity.mybatis.Employee::getDepartmentId, id));
        if (empCount > 0) {
            throw new BusinessException(BusinessException.DEPARTMENT_HAS_EMPLOYEES,
                    "该部门下有" + empCount + "名员工，无法删除");
        }
        // Check if department has child departments
        Long childCount = departmentMapper.selectCount(
                new LambdaQueryWrapper<Department>()
                        .eq(Department::getParentId, id)
                        .eq(Department::getStatus, 1));
        if (childCount > 0) {
            throw new BusinessException(BusinessException.DEPARTMENT_HAS_EMPLOYEES,
                    "该部门下有" + childCount + "个子部门，无法删除");
        }
        dept.setStatus(0);
        departmentMapper.updateById(dept);
        log.info("Department deleted: id={}, name={}", id, dept.getName());
    }

    // ---- Private helpers ----

    private DepartmentTreeVO buildTreeNode(Department dept, List<Department> allDepts, Map<Long, Long> empCountMap) {
        DepartmentTreeVO vo = new DepartmentTreeVO();
        vo.setId(dept.getId());
        vo.setName(dept.getName());
        vo.setCode(dept.getCode());
        vo.setParentId(dept.getParentId());
        vo.setLevel(dept.getLevel());
        vo.setSortOrder(dept.getSortOrder());
        vo.setManagerId(dept.getManagerId());

        // Find and attach children recursively
        List<DepartmentTreeVO> children = allDepts.stream()
                .filter(d -> dept.getId().equals(d.getParentId()))
                .map(d -> buildTreeNode(d, allDepts, empCountMap))
                .collect(Collectors.toList());
        vo.setChildren(children);

        // Recursive employee count = direct + sum of children
        long directCount = empCountMap.getOrDefault(dept.getId(), 0L);
        long childTotal = children.stream().mapToLong(DepartmentTreeVO::getEmployeeCount).sum();
        vo.setEmployeeCount((int) (directCount + childTotal));

        return vo;
    }

    private DepartmentVO toVO(Department dept) {
        DepartmentVO vo = new DepartmentVO();
        BeanUtils.copyProperties(dept, vo);
        if (dept.getParentId() != null) {
            Department parent = departmentMapper.selectById(dept.getParentId());
            vo.setParentName(parent != null ? parent.getName() : null);
        }
        return vo;
    }

    private Map<Long, Long> getEmployeeCountMap() {
        return employeeMapper.selectList(null).stream()
                .collect(Collectors.groupingBy(
                        com.ems.entity.mybatis.Employee::getDepartmentId,
                        Collectors.counting()));
    }
}
