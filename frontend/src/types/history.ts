/**
 * Operation history types.
 */

export interface OperationLogVO {
  id: number
  operationType: string
  operationTypeLabel: string
  targetType: string
  targetId: number
  targetName: string
  description: string
  oldData: string
  newData: string
  operator: string
  ipAddress: string
  createTime: string
}

export interface OperationLogQuery extends PageQuery {
  operationType?: string
  targetType?: string
  targetName?: string
  startDate?: string
  endDate?: string
}
