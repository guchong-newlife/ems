import request from './request'
import type { ApiResponse } from '@/types/common'
import type { DepartmentTreeVO, DepartmentVO } from '@/types/department'

/**
 * Get department tree (hierarchical).
 */
export function getDepartmentTree() {
  return request.get<ApiResponse<DepartmentTreeVO[]>>('/departments')
}

/**
 * Get flat department list (for dropdowns).
 */
export function getDepartmentList() {
  return request.get<ApiResponse<DepartmentVO[]>>('/departments/list')
}
