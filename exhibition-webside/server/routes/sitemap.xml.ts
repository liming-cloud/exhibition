// 站点地图：静态页 + 后端所有展会、案例、资讯、补贴政策详情页（带 lastmod 与内存缓存）
const detailSources = [
  { api: '/exhibition/page', path: '/exhibitions', priority: '0.8' },
  { api: '/cases/page', path: '/cases', priority: '0.7' },
  { api: '/information/page', path: '/news', priority: '0.7' },
  { api: '/subsidies/page', path: '/subsidies', priority: '0.8' }
]

const PAGE_SIZE = 100
const CACHE_TTL_MS = 15 * 60 * 1000

interface DetailRow {
  id: number
  createTime?: string
  updateTime?: string
}

let cachedXml = ''
let cachedAt = 0

const formatLastmod = (raw?: string) => {
  if (!raw) return ''
  const match = raw.match(/^\d{4}-\d{2}-\d{2}/)
  return match ? match[0] : ''
}

const listItems = async (url: string) => {
  const rows: DetailRow[] = []
  for (let pageNum = 1; ; pageNum++) {
    const res = await $fetch<{ total: number; rows: DetailRow[] }>(url, {
      query: { pageNum, pageSize: PAGE_SIZE }
    })
    rows.push(...(res.rows ?? []))
    if (!res.rows?.length || rows.length >= res.total) return rows
  }
}

export default defineEventHandler(async (event) => {
  const now = Date.now()
  if (cachedXml && now - cachedAt < CACHE_TTL_MS) {
    setHeader(event, 'Content-Type', 'application/xml; charset=utf-8')
    setHeader(event, 'Cache-Control', 'public, max-age=900')
    return cachedXml
  }

  const config = useRuntimeConfig(event)
  const origin = (config.public.siteUrl || getRequestURL(event, { xForwardedProto: true }).origin).replace(/\/$/, '')

  const staticEntries = [
    { path: '/', priority: '1.0', changefreq: 'daily' },
    { path: '/exhibitions', priority: '0.9', changefreq: 'daily' },
    { path: '/subsidies', priority: '0.9', changefreq: 'weekly' },
    { path: '/news', priority: '0.8', changefreq: 'daily' },
    { path: '/cases', priority: '0.8', changefreq: 'weekly' },
    { path: '/about', priority: '0.7', changefreq: 'monthly' },
    { path: '/contact', priority: '0.7', changefreq: 'monthly' }
  ]

  const detailEntries = await Promise.all(
    detailSources.map(async ({ api, path, priority }) => {
      const items = await listItems(config.apiBase + api).catch(() => [])
      return items.map(item => ({
        path: `${path}/${item.id}`,
        lastmod: formatLastmod(item.updateTime || item.createTime),
        priority
      }))
    })
  )

  const urls = [
    ...staticEntries.map(
      e => `  <url><loc>${origin}${e.path}</loc><changefreq>${e.changefreq}</changefreq><priority>${e.priority}</priority></url>`
    ),
    ...detailEntries.flat().map(e => {
      const lastmod = e.lastmod ? `<lastmod>${e.lastmod}</lastmod>` : ''
      return `  <url><loc>${origin}${e.path}</loc>${lastmod}<priority>${e.priority}</priority></url>`
    })
  ].join('\n')

  cachedXml = `<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n${urls}\n</urlset>\n`
  cachedAt = now

  setHeader(event, 'Content-Type', 'application/xml; charset=utf-8')
  setHeader(event, 'Cache-Control', 'public, max-age=900')
  return cachedXml
})
