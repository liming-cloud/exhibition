import { ElMessageBox } from 'element-plus'

/** 删除等危险操作前确认，点取消返回 false */
export function confirmDanger(message: string, title = '确认删除', confirmText = '删除'): Promise<boolean> {
  return ElMessageBox.confirm(message, title, {
    type: 'warning',
    confirmButtonText: confirmText,
    cancelButtonText: '取消',
    confirmButtonClass: 'el-button--danger'
  })
    .then(() => true)
    .catch(() => false)
}
