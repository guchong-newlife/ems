import request from './request'
import type { ApiResponse, PageResult } from '@/types/common'
import type { OperationLogVO, OperationLogQuery } from '@/types/history'

/**
 * Get paginated operation logs with filters.
 */
export function getOperationLogs(params: OperationLogQuery) {
  return request.get<ApiResponse<PageResult<OperationLogVO>>>('/operation-logs', { params })
}
