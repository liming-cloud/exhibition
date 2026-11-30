/**
 * 离线图标：页面用到的 Iconify 图标打包在 offline.json 里，运行时不访问 Iconify 在线接口
 *
 * 新增或更换图标后运行 pnpm icons 重新生成 offline.json
 *
 * @module utils/ui/iconify-loader
 */
import { addCollection, type IconifyJSON } from '@iconify/vue'
import collections from '@/assets/icons/offline.json'

for (const collection of collections as unknown as IconifyJSON[]) {
  addCollection(collection)
}
