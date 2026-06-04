/**
 * Dashboard chart data types.
 */

export interface DashboardSummary {
  departmentCount: number
  employeeCount: number
  avgSalary: number
  avgPerformanceScore: number
  activeEmployeeCount: number
}

export interface DistributionItem {
  name: string
  count: number
  percentage: number
}

export interface DepartmentDistribution {
  deptName: string
  level: number
  employeeCount: number
}

export interface SalaryDistribution {
  range: string
  count: number
}

export interface PerformanceTrend {
  period: string
  avgScore: number
  sCount: number
  aCount: number
  bCount: number
  cCount: number
  dCount: number
}
