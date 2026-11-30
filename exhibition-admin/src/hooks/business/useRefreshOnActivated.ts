/**
 * 缓存的列表页从编辑页回来时刷新数据（保留筛选条件和页码）；首次进入由 useTable 自己加载
 */
export function useRefreshOnActivated(refresh: () => unknown) {
  let first = true
  onActivated(() => {
    if (first) {
      first = false
      return
    }
    refresh()
  })
}
