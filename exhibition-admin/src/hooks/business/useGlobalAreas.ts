import { findGlobalArea } from '@/api/exhibition'
import type { GlobalArea } from '@/types/model/exhibition'

/** 全球区域（大洲、国家）只加载一次，各页面共用 */
const areas = ref<GlobalArea[]>([])
const loading = ref(false)
let pending: Promise<void> | null = null

export function useGlobalAreas() {
  if (!pending) {
    loading.value = true
    pending = findGlobalArea()
      .then((res) => {
        areas.value = res.data
      })
      .catch(() => {
        // 失败时允许下次重试
        pending = null
      })
      .finally(() => {
        loading.value = false
      })
  }
  return { areas, loading }
}
