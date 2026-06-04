/**
 * Enum dictionaries for mapping codes to display labels.
 */

export const JOB_LEVELS = [
  { value: 'P3', label: 'P3 - 初级工程师' },
  { value: 'P4', label: 'P4 - 中级工程师' },
  { value: 'P5', label: 'P5 - 高级工程师' },
  { value: 'P6', label: 'P6 - 资深工程师' },
  { value: 'P7', label: 'P7 - 技术专家' },
  { value: 'P8', label: 'P8 - 高级技术专家' },
  { value: 'P9', label: 'P9 - 首席技术专家' },
  { value: 'P10', label: 'P10 - 技术总监' },
  { value: 'P11', label: 'P11 - 高级总监' },
  { value: 'P12', label: 'P12 - 副总裁/CTO' },
]

export const CITIES = ['北京', '上海', '深圳', '杭州', '成都']

export const MARITAL_STATUS = ['未婚', '已婚', '离异', '丧偶']

export const EDUCATION = ['高中', '大专', '本科', '硕士', '博士']

export const GENDERS = ['男', '女']

export const OPERATION_TYPES = [
  { value: 'CREATE', label: '新增' },
  { value: 'UPDATE', label: '修改' },
  { value: 'DELETE', label: '删除' },
]

export const EMPLOYEE_STATUS = [
  { value: 1, label: '在职' },
  { value: 2, label: '离职' },
  { value: 3, label: '停职' },
]

export const PERFORMANCE_GRADES = [
  { value: 'S', label: 'S - 卓越', color: '#F56C6C' },
  { value: 'A', label: 'A - 优秀', color: '#E6A23C' },
  { value: 'B', label: 'B - 良好', color: '#409EFF' },
  { value: 'C', label: 'C - 待改进', color: '#909399' },
  { value: 'D', label: 'D - 不合格', color: '#C0C4CC' },
]

export function getJobLevelLabel(code: string): string {
  return JOB_LEVELS.find(j => j.value === code)?.label || code
}

export function getStatusLabel(status: number): string {
  return EMPLOYEE_STATUS.find(s => s.value === status)?.label || '未知'
}

export function getStatusType(status: number): 'success' | 'danger' | 'warning' | 'info' {
  if (status === 1) return 'success'
  if (status === 2) return 'info'
  return 'warning'
}
