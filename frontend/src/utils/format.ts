import dayjs from 'dayjs'

/**
 * Format date string to YYYY-MM-DD.
 */
export function formatDate(date?: string): string {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD')
}

/**
 * Format datetime string to YYYY-MM-DD HH:mm:ss.
 */
export function formatDateTime(date?: string): string {
  if (!date) return '-'
  return dayjs(date).format('YYYY-MM-DD HH:mm:ss')
}

/**
 * Format salary to readable string.
 */
export function formatSalary(salary?: number): string {
  if (salary == null) return '-'
  if (salary >= 10000) {
    return (salary / 10000).toFixed(1) + '万'
  }
  return salary.toLocaleString('zh-CN')
}

/**
 * Format percentage.
 */
export function formatPercent(value?: number): string {
  if (value == null) return '-'
  return value.toFixed(1) + '%'
}
