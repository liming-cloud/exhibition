<template>
  <NuxtLayout>
    <NuxtPage />
  </NuxtLayout>
</template>

<script setup lang="ts">
import zhCn from 'element-plus/dist/locale/zh-cn.mjs'
import { site } from '~/constants/site'

// 配置 Element Plus
const config = {
  locale: zhCn
}

// 提供给子组件
provide('ep-locale', config)

const { data: contactInfo } = useContactInfo()
const origin = useSiteUrl()
const toAbs = useAbsoluteUrl()
const logoUrl = toAbs(assetUrl(site.logo))

useHead({
  titleTemplate: title => (title ? `${title} - ${site.name}` : `${site.name} - 专业国际展会服务`)
})

// 全站实体与站点结构化数据（Organization + WebSite）
useJsonLd('organization', () => {
  const info = contactInfo.value
  const telephone = info?.phone?.[0] || site.hotline
  return {
    '@context': 'https://schema.org',
    '@graph': [
      {
        '@type': 'Organization',
        '@id': `${origin}/#organization`,
        name: site.company,
        alternateName: [site.name, site.brandEn],
        url: origin,
        logo: logoUrl,
        description: site.description,
        ...(info?.email ? { email: info.email } : {}),
        ...(info?.address
          ? {
              address: {
                '@type': 'PostalAddress',
                streetAddress: info.address,
                addressCountry: 'CN'
              }
            }
          : {}),
        contactPoint: [
          {
            '@type': 'ContactPoint',
            telephone,
            contactType: 'customer service',
            areaServed: 'CN',
            availableLanguage: ['zh-CN', 'en']
          }
        ]
      },
      {
        '@type': 'WebSite',
        '@id': `${origin}/#website`,
        url: origin,
        name: `${site.name}（${site.brandEn}）`,
        description: site.description,
        inLanguage: 'zh-CN',
        publisher: { '@id': `${origin}/#organization` },
        potentialAction: {
          '@type': 'SearchAction',
          target: {
            '@type': 'EntryPoint',
            urlTemplate: `${origin}/exhibitions?q={search_term_string}`
          },
          'query-input': 'required name=search_term_string'
        }
      }
    ]
  }
})
</script>

<style>
.el-pagination {
  justify-content: center;
}
</style>
