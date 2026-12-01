/**
 * 资料下载（GET /download/list，后台「资料下载」维护，只返回启用的文件）
 */
export interface DownloadFile {
    id: number
    /** 显示名，下载时作为文件名 */
    name: string
    /** 扩展名，如 xlsx */
    fileType: string
    /** 文件大小（字节） */
    fileSize: number
    updateTime: string
}
