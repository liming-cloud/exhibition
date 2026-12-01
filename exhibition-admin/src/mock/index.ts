/**
 * 原型模式（VITE_MOCK=1）的接口模拟：axios 适配器 + 内存数据
 *
 * - 展会、资讯、案例、补贴、轮播图、联系信息、顾问、资料下载与官网原型共用 exhibition-webside/mock/data.ts
 * - 报名在这里生成；登录任意密码都成功；上传的图片用本地 blob 地址
 * - 筛选、排序和后端一致；数据只在当前页面内存里，刷新后恢复
 */
import { AxiosError, type AxiosAdapter, type AxiosResponse, type InternalAxiosRequestConfig } from 'axios'
import * as seed from '../../../exhibition-webside/mock/data'
import { ContactProgress, type Registration } from '@/types/model/registration'

type Row = Record<string, any> & { id: number }
type Params = Record<string, any>

const clone = <T>(value: T): T => JSON.parse(JSON.stringify(value))
const pad = (n: number) => String(n).padStart(2, '0')
const formatTime = (d: Date) =>
  `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:00`
const today = () => formatTime(new Date()).slice(0, 10)
const now = () => formatTime(new Date())

const companies = [
  '江苏某光伏科技有限公司',
  '宁波某电梯配件有限公司',
  '深圳某储能技术股份有限公司',
  '山东某医疗器械有限公司',
  '上海某电气设备有限公司',
  '浙江某新能源科技有限公司',
  '广州某医疗科技有限公司',
  '个人 张先生'
]
const contacts = ['张伟', '李娜', '王强', '刘洋', '陈静', '杨帆', '赵磊', '周敏']
const progresses = [
  ContactProgress.UNCONTACTED,
  ContactProgress.UNCONTACTED,
  ContactProgress.CONTACTED,
  ContactProgress.REPLIED,
  ContactProgress.UNCONTACTED,
  ContactProgress.CLOSED,
  ContactProgress.CANCELLED
]

/** 报名：最近几天内陆续提交，新的在前 */
const buildRegistrations = (): Registration[] =>
  Array.from({ length: 26 }, (_, i) => {
    const exhibition = seed.exhibitions[i % seed.exhibitions.length]
    const time = formatTime(new Date(Date.now() - (i * 7 + 2) * 3600 * 1000))
    return {
      id: 26 - i,
      exhibitionId: exhibition.id,
      exhibitionName: exhibition.name,
      companyOrPersonalName: companies[i % companies.length],
      contactName: contacts[i % contacts.length],
      contactPhone: `139${String(10000000 + i * 1234567).slice(0, 8)}`,
      contactProgress: progresses[i % progresses.length],
      createTime: time,
      updateTime: time
    }
  })

const db = {
  areas: clone(seed.areas),
  exhibitions: clone(seed.exhibitions) as Row[],
  carousels: clone(seed.carousels) as Row[],
  informations: clone(seed.informations) as Row[],
  cases: clone(seed.cases) as Row[],
  subsidies: clone(seed.subsidies) as Row[],
  consultants: clone(seed.consultants) as Row[],
  contactInfo: clone(seed.contactInfo) as Record<string, any>,
  downloads: seed.downloadFiles.map((f) => ({
    ...f,
    filePath: `mock/sample-projects.${f.fileType}`,
    originalName: `${f.name}.${f.fileType}`,
    enabled: true,
    sort: 0,
    createTime: f.updateTime
  })) as Row[],
  registrations: buildRegistrations() as Row[]
}

const ok = (data?: unknown, msg = '操作成功') => ({ code: 200, msg, data })

const page = (list: Row[], params: Params) => {
  const pageNum = Math.max(Number(params.pageNum) || 1, 1)
  const pageSize = Math.min(Math.max(Number(params.pageSize) || 10, 1), 100)
  return {
    code: 200,
    msg: '查询成功',
    total: list.length,
    rows: clone(list.slice((pageNum - 1) * pageSize, pageNum * pageSize))
  }
}

const has = (v: unknown) => v !== undefined && v !== null && String(v).trim() !== ''
const like = (value: unknown, keyword: unknown) => !has(keyword) || String(value ?? '').includes(String(keyword).trim())
const byTimeDesc = (a: Row, b: Row) => String(b.createTime).localeCompare(String(a.createTime)) || b.id - a.id
const summary = (html: string) => html.replace(/<[^>]+>/g, '').replace(/\s+/g, ' ').trim().slice(0, 80)

class NotFound extends Error {}

const find = (list: Row[], id: string) => {
  const row = list.find((item) => item.id === Number(id))
  if (!row) throw new NotFound('记录不存在')
  return row
}

/** 增删改查：add / update/:id / delete/:id / detail/:id */
const crud = (list: () => Row[], fill: (row: Row) => void = () => {}) => ({
  detail: (id: string) => ok(clone(find(list(), id))),
  add: (body: Params) => {
    const rows = list()
    const row = { ...body, id: Math.max(0, ...rows.map((r) => r.id)) + 1, createTime: now(), updateTime: now() }
    fill(row)
    rows.push(row)
    return ok(undefined, '新增成功')
  },
  update: (id: string, body: Params) => {
    const row = find(list(), id)
    Object.assign(row, body, { updateTime: now() })
    fill(row)
    return ok(undefined, '修改成功')
  },
  remove: (id: string) => {
    const rows = list()
    rows.splice(rows.indexOf(find(rows, id)), 1)
    return ok(undefined, '删除成功')
  }
})

const withCountryName = (row: Row) => {
  row.countryName = db.areas.find((a) => a.id === row.country)?.countryName ?? ''
}

/** 展会列表排序与后端一致：未结束在前（主推优先、开始日期升序），已结束按开始日期倒序 */
const exhibitionOrder = (a: Row, b: Row) => {
  const t = today()
  const aEnded = a.endDate < t
  const bEnded = b.endDate < t
  if (aEnded !== bEnded) return aEnded ? 1 : -1
  if (!aEnded) {
    if (a.featured !== b.featured) return a.featured ? -1 : 1
    return a.startDate.localeCompare(b.startDate) || a.sort - b.sort
  }
  return b.startDate.localeCompare(a.startDate) || a.sort - b.sort
}

const articleList = (list: Row[], params: Params) =>
  page(
    list
      .filter((r) => like(r.title, params.title))
      .sort(byTimeDesc)
      .map((r) => ({ ...r, summary: summary(r.content ?? '') })),
    params
  )

type Handler = (match: string[], params: Params, body: any) => unknown
const routes: [string, RegExp, Handler][] = []
const on = (method: string, path: string, handler: Handler) =>
  routes.push([method, new RegExp(`^${path.replace(/:id/g, '(\\d+)')}$`), handler])

const resource = (prefix: string, list: () => Row[], fill?: (row: Row) => void) => {
  const c = crud(list, fill)
  on('get', `${prefix}/detail/:id`, ([id]) => c.detail(id))
  on('post', `${prefix}/add`, (_m, _p, body) => c.add(body))
  on('put', `${prefix}/update/:id`, ([id], _p, body) => c.update(id, body))
  on('delete', `${prefix}/delete/:id`, ([id]) => c.remove(id))
}

// 登录、改密、上传
on('post', '/auth/login', () => ok({ token: 'mock-token', expiresAt: Date.now() + 12 * 3600 * 1000 }, '登录成功'))
on('put', '/auth/password', () => ok(undefined, '密码已修改'))
on('post', '/file/upload', (_m, _p, body: FormData) => ok(URL.createObjectURL(body.get('file') as File)))

// 展会
on('get', '/exhibition/area', () => ok(clone(db.areas)))
on('get', '/exhibition/page', (_m, p) =>
  page(
    db.exhibitions
      .filter(
        (r) =>
          like(r.name, p.name) &&
          (!has(p.type) || r.exhibitionType === p.type) &&
          (!has(p.country) || r.country === Number(p.country)) &&
          (String(p.upcoming) !== 'true' || r.endDate >= today())
      )
      .sort(exhibitionOrder),
    p
  )
)
resource('/exhibition', () => db.exhibitions, withCountryName)

// 报名
on('get', '/exhibition/registration/page', (_m, p) =>
  page(
    db.registrations
      .filter(
        (r) =>
          like(r.exhibitionName, p.exhibitionName) &&
          like(r.contactName, p.contactName) &&
          (!has(p.contactProgress) || r.contactProgress === p.contactProgress)
      )
      .sort(byTimeDesc),
    p
  )
)
on('put', '/exhibition/registration/update-progress/:id', ([id], p) => {
  Object.assign(find(db.registrations, id), { contactProgress: p.progress, updateTime: now() })
  return ok(undefined, '更新成功')
})
on('get', '/exhibition/registration/detail/:id', ([id]) => ok(clone(find(db.registrations, id))))
on('delete', '/exhibition/registration/delete/:id', ([id]) => crud(() => db.registrations).remove(id))

// 资讯、案例、补贴
on('get', '/information/page', (_m, p) => articleList(db.informations, p))
resource('/information', () => db.informations)
on('get', '/cases/page', (_m, p) => articleList(db.cases, p))
resource('/cases', () => db.cases)
on('get', '/subsidies/page', (_m, p) => articleList(db.subsidies, p))
resource('/subsidies', () => db.subsidies)

// 轮播图：按排序升序
on('get', '/carousel/page', (_m, p) =>
  page(
    db.carousels
      .filter((r) => like(r.title, p.title) && (!has(p.status) || r.status === Number(p.status)))
      .sort((a, b) => a.sort - b.sort || a.id - b.id),
    p
  )
)
resource('/carousel', () => db.carousels)

// 联系信息、顾问
on('get', '/contact/info', () => ok(clone(db.contactInfo)))
on('put', '/contact/update', (_m, _p, body) => {
  Object.assign(db.contactInfo, body)
  return ok(undefined, '修改成功')
})
on('get', '/contact/consultants', () => ok(clone([...db.consultants].sort((a, b) => a.sort - b.sort || a.id - b.id))))
resource('/contact/consultants', () => db.consultants)

// 资料下载：只记文件名和大小，不保存内容
const fileFields = (file: File) => ({
  filePath: `mock/${file.name}`,
  originalName: file.name,
  fileSize: file.size,
  updateTime: now()
})
on('get', '/download/all', () => ok(clone([...db.downloads].sort((a, b) => a.sort - b.sort || a.id - b.id))))
on('post', '/download/add', (_m, _p, body: FormData) => {
  const id = Math.max(0, ...db.downloads.map((r) => r.id)) + 1
  const file = body.get('file') as File
  db.downloads.push({ id, name: body.get('name'), enabled: true, sort: 0, createTime: now(), ...fileFields(file) })
  return ok(undefined, '上传成功')
})
on('post', '/download/replace/:id', ([id], _p, body: FormData) => {
  Object.assign(find(db.downloads, id), fileFields(body.get('file') as File))
  return ok(undefined, '替换成功')
})
on('put', '/download/update/:id', ([id], _p, body) => {
  Object.assign(find(db.downloads, id), body, { updateTime: now() })
  return ok(undefined, '修改成功')
})

const parseBody = (data: unknown) => {
  if (typeof data !== 'string') return data
  try {
    return JSON.parse(data)
  } catch {
    return data
  }
}

export const mockAdapter: AxiosAdapter = async (config: InternalAxiosRequestConfig) => {
  // 模拟网络延迟，便于看到加载状态
  await new Promise((resolve) => setTimeout(resolve, 250))
  const method = (config.method ?? 'get').toLowerCase()
  const url = (config.url ?? '').replace(/^\/api/, '').split('?')[0]
  const respond = (status: number, data: unknown): AxiosResponse => ({
    data,
    status,
    statusText: String(status),
    headers: {},
    config
  })

  for (const [m, pattern, handler] of routes) {
    const match = m === method ? url.match(pattern) : null
    if (!match) continue
    try {
      return respond(200, handler(match.slice(1), config.params ?? {}, parseBody(config.data)))
    } catch (err) {
      const status = err instanceof NotFound ? 404 : 500
      const response = respond(status, { code: status, msg: (err as Error).message })
      throw new AxiosError((err as Error).message, String(status), config, null, response)
    }
  }
  const response = respond(404, { code: 404, msg: `原型未模拟该接口：${method.toUpperCase()} ${url}` })
  throw new AxiosError(response.data.msg, '404', config, null, response)
}
