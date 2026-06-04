import { ElMessageBox, ElMessage } from 'element-plus'

/**
 * Confirmation dialog helper for delete and other destructive operations.
 */
export function useConfirm() {
  const confirmDelete = (name: string): Promise<void> => {
    return ElMessageBox.confirm(
      `确定要删除员工【${name}】吗？此操作不可撤销。`,
      '确认删除',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning',
        confirmButtonClass: 'el-button--danger',
      }
    ).then(() => {
      ElMessage.success('删除成功')
    })
  }

  const confirmAction = (message: string, title = '确认操作'): Promise<void> => {
    return ElMessageBox.confirm(message, title, {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning',
    })
  }

  return { confirmDelete, confirmAction }
}
