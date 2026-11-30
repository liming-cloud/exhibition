import request from '@/utils/request'
import type { ApiResponse } from '@/types/model/common'

/** 上传文件，返回相对路径（用 getImageUrl 转成可访问地址） */
export function uploadFile(file: File) {
  const data = new FormData()
  data.append('file', file)
  return request<ApiResponse<string>>({
    url: '/file/upload',
    method: 'post',
    data,
    timeout: 60000
  })
}
