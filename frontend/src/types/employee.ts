/**
 * Employee types for frontend.
 */

/** Employee list item (table row) */
export interface EmployeeVO {
  id: number
  employeeNo: string
  name: string
  phone: string
  email: string
  jobLevel: string
  departmentId: number
  departmentName: string
  city: string
  status: number
  statusLabel: string
  createTime: string
  updateTime: string
}

/** Employee full detail */
export interface EmployeeDetailVO extends EmployeeVO {
  // MongoDB detail
  age: number
  gender: string
  maritalStatus: string
  education: string
  school: string
  major: string
  graduationDate: string
  homeAddress: string
  emergencyContact: {
    name: string
    relation: string
    phone: string
  }
  entryDate: string
  jobLevelHistory: JobLevelHistoryItem[]
  salary: number
  recentPerformance: any
  recentSalary: any
}

export interface JobLevelHistoryItem {
  level: string
  effectiveDate: string
  reason: string
}

/** Employee list query params */
export interface EmployeeQuery extends PageQuery {
  name?: string
  departmentId?: number
  city?: string
  jobLevel?: string
  status?: number
  employeeNo?: string
}

/** Employee create form */
export interface EmployeeCreateForm {
  // Basic
  name: string
  phone: string
  email: string
  jobLevel: string
  departmentId: number | null
  city: string
  // Detail
  age: number | null
  gender: string
  maritalStatus: string
  education: string
  school: string
  major: string
  graduationDate: string
  homeAddress: string
  emergencyName: string
  emergencyRelation: string
  emergencyPhone: string
  entryDate: string
  salary: number | null
}

/** Employee update form (all fields optional) */
export type EmployeeUpdateForm = Partial<EmployeeCreateForm> & { status?: number }
