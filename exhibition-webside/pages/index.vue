<template>
  <div>
    <h1 class="sr-only">雅博展览（TOPEXPO）- 专注国际能源展、电梯展、医疗展一站式海外参展服务商</h1>
    <!-- 1 通栏轮播（R2），后台可配链接 -->
    <HomeCarousel />

    <!-- 2 重点及热门展会（#71）：后台勾选「主推」的展会，方块卡片 -->
    <section class="py-12 md:py-16">
      <div class="container">
        <div class="flex flex-wrap items-end justify-between gap-4 mb-6">
          <div>
            <p class="section-eyebrow">Featured Exhibitions</p>
            <h2 class="section-title">重点及热门展会</h2>
          </div>
          <NuxtLink to="/exhibitions" class="text-sm text-primary-600 hover:text-primary-700">
            查看全部展会<i class="fas fa-arrow-right ml-1 text-xs"></i>
          </NuxtLink>
        </div>
        <HomeFeatured :items="featured" />
      </div>
    </section>

    <!-- 3 地图搜索：全球展会分布 + 国家标签，点地图或国家标签显示该国展会 -->
    <section class="py-12 md:py-16 bg-neutral-50">
      <div class="container">
        <div class="flex flex-wrap items-end justify-between gap-6">
          <div>
            <p class="section-eyebrow">Global Network</p>
            <h2 class="section-title">全球展会分布</h2>
            <p class="section-desc">
              <span class="hidden sm:inline">点击地图上的国家，查看该国展会</span>
              <span class="sm:hidden">按国家查看下方展会</span>
            </p>
          </div>
          <dl class="flex gap-8 md:gap-12">
            <div v-for="stat in stats" :key="stat.label">
              <dt class="text-xs text-neutral-500">{{ stat.label }}</dt>
              <dd class="mt-1 text-3xl font-bold text-primary-600"><CountUp :value="stat.value" /></dd>
            </div>
          </dl>
        </div>

        <!-- 手机端地图太小、打点点不准：不渲染地图，直接用下方「展会项目」的国家标签 -->
        <div class="mt-6 hidden sm:block rounded-lg bg-white border border-neutral-200 overflow-hidden">
          <ClientOnly>
            <WorldMap
              v-if="showMap"
              :countries="countries"
              :selected="selectedCountry"
              @select="selectFromMap"
            />
            <template #fallback>
              <div class="h-[360px] lg:h-[440px]"></div>
            </template>
          </ClientOnly>
        </div>

        <div ref="boardRef" class="mt-10 scroll-mt-24">
          <p class="section-eyebrow">Our Projects</p>
          <h2 class="section-title">展会项目</h2>
          <p class="section-desc mb-6">我们代理和组织的海外展会，按国家查看</p>
          <HomeExhibitionBoard
            v-model="selectedCountry"
            :countries="countries"
            :upcoming="upcoming"
          />
        </div>
      </div>
    </section>

    <!-- 4 我们的服务（R3） -->
    <section class="py-12">
      <div class="container">
        <div class="flex flex-wrap items-end justify-between gap-4 mb-6">
          <div>
            <p class="section-eyebrow">Our Services</p>
            <h2 class="section-title">我们的服务</h2>
          </div>
          <NuxtLink to="/contact" class="text-sm text-primary-600 hover:text-primary-700">
            咨询参展方案<i class="fas fa-arrow-right ml-1 text-xs"></i>
          </NuxtLink>
        </div>
        <HomeServices />
      </div>
    </section>

    <!-- 5 常见问题（FAQ，面向用户与 AI 检索直出） -->
    <section class="py-12">
      <div class="container">
        <p class="section-eyebrow">FAQ</p>
        <h2 class="section-title">海外参展常见问题</h2>
        <p class="section-desc mb-6">关于海外展会选展、展位预订、一站式出展服务与参展补贴的常见解答</p>
        <div class="divide-y divide-neutral-200 rounded-lg border border-neutral-200 bg-white">
          <details v-for="(item, idx) in homeFaqs" :key="item.question" :open="idx === 0" class="group p-5">
            <summary class="flex cursor-pointer list-none items-center justify-between gap-4 font-medium text-neutral-900">
              <span>{{ item.question }}</span>
              <i class="fas fa-chevron-down text-xs text-neutral-400 transition-transform group-open:rotate-180"></i>
            </summary>
            <p class="mt-3 text-sm leading-relaxed text-neutral-600">{{ item.answer }}</p>
          </details>
        </div>
      </div>
    </section>

    <!-- 6 联系方式（#71） -->
    <section class="py-12 md:py-16 bg-neutral-50">
      <div class="container">
        <p class="section-eyebrow">Contact Us</p>
        <h2 class="section-title">联系方式</h2>
        <p class="section-desc mb-6">告诉我们您的行业和目标市场，顾问免费为您推荐合适的展会</p>
        <HomeContact />
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
import HomeCarousel from '~/components/home/HomeCarousel.vue'
import HomeServices from '~/components/home/HomeServices.vue'
import HomeExhibitionBoard from '~/components/home/HomeExhibitionBoard.vue'
import WorldMap from '~/components/home/WorldMap.vue'
import HomeFeatured from '~/components/home/HomeFeatured.vue'
import HomeContact from '~/components/home/HomeContact.vue'
import CountUp from '~/components/common/CountUp.vue'
import { homeFaqs } from '~/constants/site'

const api = useApi()
// 选中国家后列出该国 6 个展会，其余点「查看更多」进展会列表
const HOME_UPCOMING_LIMIT = 6
// 重点及热门展会最多 10 个（两行）
const HOME_FEATURED_LIMIT = 10

const { data: featuredData } = await useAsyncData('home-featured', () =>
  api.exhibition.getFeatured(true)
)
const featured = computed(() => (featuredData.value ?? []).slice(0, HOME_FEATURED_LIMIT))

// 有展会的国家及数量：地图、国家标签、信任数字共用
const { data: countryData } = await useAsyncData('home-countries', () => api.exhibition.getCountries())
const countries = computed(() => countryData.value ?? [])

const stats = computed(() => exhibitionStats(countries.value))

const selectedCountry = ref<number | null>(null)

// 选中国家的即将开始展会：没选国家时不查
const { data: upcomingData } = await useAsyncData(
  'home-upcoming',
  () =>
    selectedCountry.value === null
      ? null
      : api.exhibition.getList({
          pageNum: 1,
          pageSize: HOME_UPCOMING_LIMIT,
          upcoming: true,
          country: selectedCountry.value
        }),
  { watch: [selectedCountry] }
)
const upcoming = computed(() => upcomingData.value?.rows ?? [])

// 只在 sm（640px）及以上加载地图
const showMap = ref(false)
onMounted(() => (showMap.value = window.matchMedia('(min-width: 640px)').matches))
const boardRef = ref<HTMLElement | null>(null)

const selectFromMap = (countryId: number) => {
  selectedCountry.value = countryId
  boardRef.value?.scrollIntoView({ behavior: 'smooth', block: 'start' })
}

usePageSeo({
  path: '/',
  description: () =>
    `雅博展览是一站式海外参展服务商，覆盖 ${stats.value[0].value} 个国家的能源、电梯、医疗等行业展会，提供展位预订、展台搭建、签证行程与补贴申请一站式服务`
})

useJsonLd('home-faq', {
  '@context': 'https://schema.org',
  '@type': 'FAQPage',
  mainEntity: homeFaqs.map(item => ({
    '@type': 'Question',
    name: item.question,
    acceptedAnswer: {
      '@type': 'Answer',
      text: item.answer
    }
  }))
})
</script>
