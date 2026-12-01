import type { ApiResponse } from '~/types/common'
import type { DownloadFile } from '~/types/download'
import { useHttp } from '~/composables/useHttp'

/**
 * 资料下载 API
 */
export function useDownloadApi() {
    return {
        /**
         * 启用的下载文件（没有文件或接口出错时返回空列表，页面不显示下载入口）
         */
        list: async () => {
            try {
                const res = await useHttp<ApiResponse<DownloadFile[]>>('/download/list', { method: 'GET' })
                return res.data ?? []
            } catch {
                return []
            }
        }
    }
}
