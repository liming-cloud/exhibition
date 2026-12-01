import request from '@/utils/request'
import type { ApiResponse } from '@/types/model/common'
import type { DownloadFile } from '@/types/model/download'

/** 全部资料（含停用的），按排序升序 */
export function listDownload() {
  return request<ApiResponse<DownloadFile[]>>({
    url: '/download/all',
    method: 'get'
  })
}

/** 上传新资料（默认启用） */
export function addDownload(name: string, file: File) {
  const data = new FormData()
  data.append('name', name)
  data.append('file', file)
  return request<ApiResponse<void>>({
    url: '/download/add',
    method: 'post',
    data,
    timeout: 60000
  })
}

/** 替换文件，显示名和启用状态不变 */
export function replaceDownload(id: number, file: File) {
  const data = new FormData()
  data.append('file', file)
  return request<ApiResponse<void>>({
    url: `/download/replace/${id}`,
    method: 'post',
    data,
    timeout: 60000
  })
}

/** 改显示名、启用停用、排序 */
export function updateDownload(id: number, data: Pick<DownloadFile, 'name' | 'enabled' | 'sort'>) {
  return request<ApiResponse<void>>({
    url: `/download/update/${id}`,
    method: 'put',
    data
  })
}
