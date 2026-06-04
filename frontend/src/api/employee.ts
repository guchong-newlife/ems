import request from './request'
import type { ApiResponse, PageResult } from '@/types/common'
import type { EmployeeVO, EmployeeDetailVO, EmployeeQuery, EmployeeCreateForm, EmployeeUpdateForm } from '@/types/employee'

/**
 * Get paginated employee list with filters.
 */
export function getEmployeeList(params: EmployeeQuery) {
  return request.get<ApiResponse<PageResult<EmployeeVO>>>('/employees', { params })
}

/**
 * Get employee full detail.
 */
export function getEmployeeDetail(id: number) {
  return request.get<ApiResponse<EmployeeDetailVO>>(`/employees/${id}`)
}

/**
 * Create a new employee.
 */
export function createEmployee(data: EmployeeCreateForm) {
  return request.post<ApiResponse<EmployeeDetailVO>>('/employees', data)
}

/**
 * Update an employee.
 */
export function updateEmployee(id: number, data: EmployeeUpdateForm) {
  return request.put<ApiResponse<EmployeeDetailVO>>(`/employees/${id}`, data)
}

/**
 * Delete (soft-delete) an employee.
 */
export function deleteEmployee(id: number) {
  return request.delete<ApiResponse<void>>(`/employees/${id}`)
}
