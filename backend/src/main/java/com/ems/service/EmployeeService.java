package com.ems.service;

import com.ems.dto.EmployeeCreateDTO;
import com.ems.dto.EmployeeQueryDTO;
import com.ems.dto.EmployeeUpdateDTO;
import com.ems.vo.EmployeeDetailVO;
import com.ems.vo.EmployeeVO;
import com.ems.vo.PageResult;

/**
 * Employee service interface.
 */
public interface EmployeeService {

    /**
     * Paginated employee list with optional filters.
     */
    PageResult<EmployeeVO> getEmployeeList(EmployeeQueryDTO query);

    /**
     * Get employee full detail (merged from MySQL + MongoDB).
     */
    EmployeeDetailVO getEmployeeDetail(Long id);

    /**
     * Create employee with both MySQL basic info and MongoDB detail.
     * Returns the newly created employee's ID.
     */
    EmployeeDetailVO createEmployee(EmployeeCreateDTO dto);

    /**
     * Update employee basic info and detail fields.
     * Only non-null fields in the DTO are updated.
     */
    EmployeeDetailVO updateEmployee(Long id, EmployeeUpdateDTO dto);

    /**
     * Soft-delete employee (set status=2).
     */
    void deleteEmployee(Long id);
}
