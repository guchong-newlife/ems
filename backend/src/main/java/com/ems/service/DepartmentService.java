package com.ems.service;

import com.ems.dto.DepartmentDTO;
import com.ems.vo.DepartmentTreeVO;
import com.ems.vo.DepartmentVO;

import java.util.List;

/**
 * Department service interface.
 */
public interface DepartmentService {

    /**
     * Get department tree (all active departments, hierarchical).
     */
    List<DepartmentTreeVO> getDepartmentTree();

    /**
     * Get flat department list (for dropdowns).
     */
    List<DepartmentVO> getAllDepartments();

    /**
     * Get single department by ID.
     */
    DepartmentVO getDepartmentById(Long id);

    /**
     * Create a department.
     */
    DepartmentVO createDepartment(DepartmentDTO dto);

    /**
     * Update a department.
     */
    DepartmentVO updateDepartment(Long id, DepartmentDTO dto);

    /**
     * Soft-delete a department (fails if has employees).
     */
    void deleteDepartment(Long id);
}
