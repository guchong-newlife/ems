/**
 * Department types.
 */

export interface DepartmentTreeVO {
  id: number
  name: string
  code: string
  parentId: number | null
  level: number
  sortOrder: number
  managerId: number | null
  managerName: string | null
  employeeCount: number
  children: DepartmentTreeVO[]
}

export interface DepartmentVO {
  id: number
  name: string
  code: string
  parentId: number | null
  parentName: string | null
  level: number
  sortOrder: number
  status: number
  employeeCount: number
}
