// 资料下载入口（首页、展会列表、展会详情、页脚）共用同一个 key，一次请求；做法同 useContactInfo
const formatSize = (bytes: number) =>
  bytes >= 1024 * 1024 ? `${(bytes / 1024 / 1024).toFixed(1)} MB` : `${Math.max(1, Math.round(bytes / 1024))} KB`

export const useDownloadFiles = () => {
  const api = useApi()
  const { data } = useAsyncData('site-downloads', () => api.download.list(), {
    dedupe: 'defer',
    getCachedData: (key, nuxtApp) => nuxtApp.payload.data[key] ?? nuxtApp.static.data[key]
  })
  return computed(() =>
    (data.value ?? []).map(file => ({
      id: file.id,
      name: file.name,
      href: downloadUrl(file.id),
      // 同源时浏览器按这个名字保存；正式环境以后端 Content-Disposition 为准
      fileName: `${file.name}.${file.fileType}`,
      meta: `${file.fileType}，${formatSize(file.fileSize)}`,
      icon: file.fileType === 'pdf' ? 'fa-file-pdf' : 'fa-file-excel'
    }))
  )
}
