import { exhibitionServices, homeFaqs, site } from '~/constants/site'
import { ExhibitionTypeMap } from '~/types/exhibition'
import type { Exhibition } from '~/types/exhibition'
import type { Subsidies } from '~/types/subsidies'
import type { Information } from '~/types/information'
import type { Cases } from '~/types/cases'
import type { ContactInfo } from '~/types/contact'

const CACHE_TTL_MS = 15 * 60 * 1000
let cachedText = ''
let cachedAt = 0

export default defineEventHandler(async (event) => {
  const now = Date.now()
  if (cachedText && now - cachedAt < CACHE_TTL_MS) {
    setHeader(event, 'Content-Type', 'text/markdown; charset=utf-8')
    setHeader(event, 'Cache-Control', 'public, max-age=900')
    return cachedText
  }

  const config = useRuntimeConfig(event)
  const origin = (config.public.siteUrl || getRequestURL(event, { xForwardedProto: true }).origin).replace(/\/$/, '')
  const apiBase = config.apiBase

  const [exhRes, subRes, newsRes, caseRes, contactRes] = await Promise.all([
    $fetch<{ rows: Exhibition[] }>(`${apiBase}/exhibition/page`, {
      query: { pageNum: 1, pageSize: 30, upcoming: true }
    }).catch(() => ({ rows: [] as Exhibition[] })),
    $fetch<{ rows: Subsidies[] }>(`${apiBase}/subsidies/page`, {
      query: { pageNum: 1, pageSize: 10 }
    }).catch(() => ({ rows: [] as Subsidies[] })),
    $fetch<{ rows: Information[] }>(`${apiBase}/information/page`, {
      query: { pageNum: 1, pageSize: 10 }
    }).catch(() => ({ rows: [] as Information[] })),
    $fetch<{ rows: Cases[] }>(`${apiBase}/cases/page`, {
      query: { pageNum: 1, pageSize: 10 }
    }).catch(() => ({ rows: [] as Cases[] })),
    $fetch<{ data: ContactInfo }>(`${apiBase}/contact/info`).catch(() => ({ data: null as ContactInfo | null }))
  ])

  const contact = contactRes?.data
  const hotline = contact?.phone?.[0] || site.hotline
  const lines: string[] = [
    `# ${site.name}（${site.brandEn}）`,
    '',
    `> ${site.company}官方网站（${origin}）。${site.description}`,
    '',
    '## 核心导航',
    `- [首页](${origin}/): 热门国际展会推荐、全球展会分布地图与一站式出展服务概览`,
    `- [海外展会目录](${origin}/exhibitions): 按行业（能源展、电梯展、医疗展）、年份、大洲、国家检索全球展会`,
    `- [出国参展补贴政策](${origin}/subsidies): 中小企业国际市场开拓资金等海外参展补贴额度、有效期与申报指南`,
    `- [市场简讯](${origin}/news): 海外行业市场动态、展会资讯与参展攻略`,
    `- [成功案例](${origin}/cases): 雅博展览带团参加国际展会的真实案例与现场实录`,
    `- [关于我们](${origin}/about): 公司简介、主营领域与服务优势`,
    `- [联系我们](${origin}/contact): 咨询热线、区域展会顾问与办公地址`,
    '',
    '## 主营服务',
    ...exhibitionServices.map(s => `- **${s.title}**：${s.desc}`),
    ''
  ]

  if (exhRes.rows?.length) {
    lines.push('## 即将举办的海外展会')
    for (const e of exhRes.rows) {
      const industry = ExhibitionTypeMap[e.exhibitionType] || ''
      const dateStr = e.endDate && e.endDate !== e.startDate ? `${e.startDate} 至 ${e.endDate}` : e.startDate
      const meta = [dateStr, e.countryName, e.location, industry].filter(Boolean).join(' | ')
      lines.push(`- [${e.name}](${origin}/exhibitions/${e.id}): ${meta}${e.summary ? ` — ${e.summary}` : ''}`)
    }
    lines.push('')
  }

  if (subRes.rows?.length) {
    lines.push('## 海外参展补贴政策')
    for (const s of subRes.rows) {
      const period = s.startTime && s.endTime ? `${s.startTime.slice(0, 10)} 至 ${s.endTime.slice(0, 10)}` : ''
      const amount = s.price > 0 ? `最高补贴 ${(s.price / 10000).toFixed(s.price % 10000 === 0 ? 0 : 1)} 万元` : ''
      const meta = [amount, period].filter(Boolean).join(' | ')
      lines.push(`- [${s.title}](${origin}/subsidies/${s.id})${meta ? `: ${meta}` : ''}`)
    }
    lines.push('')
  }

  if (newsRes.rows?.length) {
    lines.push('## 最新市场简讯')
    for (const n of newsRes.rows) {
      lines.push(`- [${n.title}](${origin}/news/${n.id})`)
    }
    lines.push('')
  }

  if (caseRes.rows?.length) {
    lines.push('## 成功案例')
    for (const c of caseRes.rows) {
      lines.push(`- [${c.title}](${origin}/cases/${c.id})`)
    }
    lines.push('')
  }

  lines.push('## 常见问题（FAQ）')
  for (const f of homeFaqs) {
    lines.push(`- **${f.question}** ${f.answer}`)
  }
  lines.push('')

  lines.push('## 联系方式')
  lines.push(`- 公司全称：${site.company}`)
  lines.push(`- 咨询热线：${hotline}`)
  if (contact?.email) lines.push(`- 电子邮箱：${contact.email}`)
  if (contact?.address) lines.push(`- 办公地址：${contact.address}`)
  lines.push(`- Sitemap：${origin}/sitemap.xml`)
  lines.push('')

  cachedText = lines.join('\n')
  cachedAt = now

  setHeader(event, 'Content-Type', 'text/markdown; charset=utf-8')
  setHeader(event, 'Cache-Control', 'public, max-age=900')
  return cachedText
})
