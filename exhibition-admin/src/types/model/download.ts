/** 资料下载（官网首页、展会列表、展会详情、页脚提供下载） */
export interface DownloadFile {
  id: number
  /** 显示名，官网下载时作为文件名 */
  name: string
  /** 相对上传目录的路径 */
  filePath: string
  /** 上传时的原始文件名 */
  originalName: string
  /** 文件大小（字节） */
  fileSize: number
  /** 停用后官网不显示 */
  enabled: boolean
  /** 排序，小的在前 */
  sort: number
  createTime?: string
  updateTime?: string
}
