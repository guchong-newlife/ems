import request from './request'
import type { ApiResponse } from '@/types/common'
import type {
  DashboardSummary,
  DistributionItem,
  DepartmentDistribution,
  SalaryDistribution,
  PerformanceTrend,
} from '@/types/dashboard'

export function getDashboardSummary() {
  return request.get<ApiResponse<DashboardSummary>>('/dashboard/summary')
}

export function getDepartmentDistribution() {
  return request.get<ApiResponse<DepartmentDistribution[]>>('/dashboard/department-distribution')
}

export function getAgeDistribution() {
  return request.get<ApiResponse<DistributionItem[]>>('/dashboard/age-distribution')
}

export function getCityDistribution() {
  return request.get<ApiResponse<DistributionItem[]>>('/dashboard/city-distribution')
}

export function getPerformanceDistribution() {
  return request.get<ApiResponse<DistributionItem[]>>('/dashboard/performance-distribution')
}

export function getSalaryDistribution() {
  return request.get<ApiResponse<SalaryDistribution[]>>('/dashboard/salary-distribution')
}

export function getPerformanceTrend() {
  return request.get<ApiResponse<PerformanceTrend[]>>('/dashboard/performance-trend')
}
