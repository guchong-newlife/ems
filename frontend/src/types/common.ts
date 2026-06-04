/**
 * Unified API response format.
 */
export interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
  timestamp: number
}

/**
 * Paginated response wrapper.
 */
export interface PageResult<T> {
  records: T[]
  total: number
  page: number
  size: number
  pages: number
}

/**
 * Pagination query params.
 */
export interface PageQuery {
  page: number
  size: number
}
