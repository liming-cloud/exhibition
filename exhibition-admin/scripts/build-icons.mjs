// 生成离线图标：扫描 src 里用到的 Iconify 图标（如 ri:home-line），从 Iconify API 取出写进 src/assets/icons/offline.json。
// 页面运行时不再访问 Iconify 在线接口（国内服务器访问不稳定）。新增或更换图标后运行：pnpm icons
import { readdirSync, readFileSync, statSync, writeFileSync } from 'node:fs'
import { join } from 'node:path'

const SRC = new URL('../src', import.meta.url).pathname
const OUT = new URL('../src/assets/icons/offline.json', import.meta.url).pathname
// icon="ri:xxx"、icon: 'ri:xxx'、'ri:xxx' 等写法里的「前缀:名称」
const PATTERN = /['"`]([a-z0-9]+(?:-[a-z0-9]+)*):([a-z0-9]+(?:-[a-z0-9]+)*)['"`]/g
const PREFIXES = new Set(['ri', 'icon-park-outline', 'ix', 'fluent', 'iconamoon', 'vaadin'])

const files = (dir) =>
  readdirSync(dir).flatMap((name) => {
    const path = join(dir, name)
    return statSync(path).isDirectory() ? files(path) : /\.(vue|ts)$/.test(name) ? [path] : []
  })

const icons = new Map()
for (const file of files(SRC)) {
  for (const [, prefix, name] of readFileSync(file, 'utf8').matchAll(PATTERN)) {
    if (!PREFIXES.has(prefix)) continue
    if (!icons.has(prefix)) icons.set(prefix, new Set())
    icons.get(prefix).add(name)
  }
}

const collections = []
for (const [prefix, names] of [...icons].sort()) {
  const url = `https://api.iconify.design/${prefix}.json?icons=${[...names].sort().join(',')}`
  const data = await (await fetch(url)).json()
  const missing = data.not_found ?? []
  if (missing.length) console.warn(`未找到 ${prefix}: ${missing.join(', ')}`)
  delete data.not_found
  delete data.lastModified
  collections.push(data)
  console.log(`${prefix}: ${Object.keys(data.icons).length} 个`)
}
writeFileSync(OUT, JSON.stringify(collections) + '\n')
