import { site } from '~/constants/site'

type MaybeGetter<T> = T | Ref<T> | ComputedRef<T> | (() => T)

const resolve = <T>(v: MaybeGetter<T>): T => (typeof v === 'function' ? (v as () => T)() : unref(v))

/** 规范站点域名（去尾斜杠），须在 setup 上下文内调用 */
export const useSiteUrl = () => {
  const configured = useRuntimeConfig().public.siteUrl
  return (configured || site.url).replace(/\/$/, '')
}

/** 生成纯函数形式的绝对路径转换器（闭包缓存 origin，可安全在 useHead/computed 回调中使用） */
export const useAbsoluteUrl = () => {
  const origin = useSiteUrl()
  return (path?: string | null) => {
    if (!path) return ''
    if (/^https?:\/\//i.test(path)) return path
    return `${origin}/${path.replace(/^\//, '')}`
  }
}

/** 注入 JSON-LD 结构化数据，按 key 去重并在响应式数据变化时自动更新 */
export const useJsonLd = (id: string, schema: MaybeGetter<Record<string, unknown> | null | undefined>) => {
  const serialized = computed(() => {
    const data = resolve(schema)
    return data ? JSON.stringify(data) : ''
  })

  useHead(() => {
    if (!serialized.value) return {}
    return {
      script: [
        {
          key: `ld-${id}`,
          type: 'application/ld+json',
          innerHTML: serialized.value
        }
      ]
    }
  })
}

export interface PageSeoOptions {
  title?: MaybeGetter<string | undefined>
  description?: MaybeGetter<string | undefined>
  /** 规范路径（不含域名），默认取当前 route.path（去掉 query 参数） */
  path?: MaybeGetter<string | undefined>
  image?: MaybeGetter<string | undefined>
  type?: 'website' | 'article'
  /** 用于站内搜索结果页等不希望被收录的场景 */
  noindex?: MaybeGetter<boolean>
}

/** 统一设置页面 Title、Description、Canonical、Open Graph 与 Twitter Card */
export const usePageSeo = (options: PageSeoOptions = {}) => {
  const route = useRoute()
  const toAbs = useAbsoluteUrl()
  const defaultOgImage = toAbs(assetUrl(site.logo))

  const canonical = computed(() => {
    const rawPath = options.path !== undefined ? resolve(options.path) : route.path
    return toAbs(rawPath || '/')
  })

  const fullTitle = computed(() => {
    const t = options.title !== undefined ? resolve(options.title) : undefined
    return t ? `${t} - ${site.name}` : `${site.name} - 专业国际展会服务`
  })

  const desc = computed(() => {
    const d = options.description !== undefined ? resolve(options.description) : undefined
    return d || site.description
  })

  const ogImage = computed(() => {
    const img = options.image !== undefined ? resolve(options.image) : undefined
    return img ? toAbs(img) : defaultOgImage
  })

  const robots = computed(() => {
    if (options.noindex !== undefined && resolve(options.noindex)) {
      return 'noindex, follow'
    }
    return undefined
  })

  useSeoMeta({
    title: options.title !== undefined ? () => resolve(options.title!) : undefined,
    description: () => desc.value,
    robots: () => robots.value,
    ogSiteName: site.name,
    ogLocale: 'zh_CN',
    ogType: options.type ?? 'website',
    ogTitle: () => fullTitle.value,
    ogDescription: () => desc.value,
    ogUrl: () => canonical.value,
    ogImage: () => ogImage.value,
    twitterCard: 'summary_large_image',
    twitterTitle: () => fullTitle.value,
    twitterDescription: () => desc.value,
    twitterImage: () => ogImage.value
  })

  useHead(() => ({
    link: [{ key: 'canonical', rel: 'canonical', href: canonical.value }]
  }))
}
