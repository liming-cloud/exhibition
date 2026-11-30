<!-- 概览：待办与内容统计，全部用现有列表接口统计 -->
<template>
  <div class="dashboard">
    <div class="welcome art-card">
      <div>
        <h2>{{ greeting }}，欢迎回来</h2>
        <p>今天是 {{ todayText }}。<template v-if="stats.pending > 0">有 <b>{{ stats.pending }}</b> 条新报名等待联系。</template><template v-else>新报名都已跟进。</template></p>
      </div>
      <div class="quick">
        <ElButton v-for="item in quickAdds" :key="item.path" @click="router.push(item.path)">
          <ArtSvgIcon :icon="item.icon" class="mr-1" />{{ item.label }}
        </ElButton>
      </div>
    </div>

    <ElRow :gutter="16" class="mt-4">
      <ElCol v-for="card in statCards" :key="card.title" :xs="24" :sm="12" :lg="6" class="mb-4">
        <RouterLink :to="card.link">
          <ArtStatsCard
            :icon="card.icon"
            :icon-style="card.iconStyle"
            :title="card.title"
            :count="card.count"
            :description="card.description"
            show-arrow
          />
        </RouterLink>
      </ElCol>
    </ElRow>

    <ElRow :gutter="16">
      <ElCol :xs="24" :lg="14" class="mb-4">
        <ElCard shadow="never" class="h-full">
          <template #header>
            <div class="card-head">
              <span>即将开始 / 进行中的展会</span>
              <RouterLink to="/exhibition/list" class="more">全部展会</RouterLink>
            </div>
          </template>
          <ElTable v-loading="loading" :data="upcoming" :show-header="false" empty-text="没有未结束的展会">
            <ElTableColumn width="128">
              <template #default="{ row }">
                <span class="date">{{ row.startDate.slice(5) }} ~ {{ row.endDate.slice(5) }}</span>
              </template>
            </ElTableColumn>
            <ElTableColumn min-width="240">
              <template #default="{ row }">
                <RouterLink :to="`/exhibition/edit/${row.id}`" class="row-title" :title="row.name">{{ row.name }}</RouterLink>
                <div class="row-sub">{{ row.countryName }} · {{ row.location }}</div>
              </template>
            </ElTableColumn>
            <ElTableColumn width="150" align="right">
              <template #default="{ row }">
                <ElTag v-if="row.featured" type="warning" effect="dark" size="small" class="mr-1">主推</ElTag>
                <ElTag v-if="row.startDate <= today" type="success" size="small" effect="plain">进行中</ElTag>
                <ElTag v-else size="small" effect="plain">{{ daysLeft(row.startDate) }} 天后</ElTag>
              </template>
            </ElTableColumn>
          </ElTable>
        </ElCard>
      </ElCol>
      <ElCol :xs="24" :lg="10" class="mb-4">
        <ElCard shadow="never" class="h-full">
          <template #header>
            <div class="card-head">
              <span>最近报名</span>
              <RouterLink to="/exhibition/registration" class="more">全部报名</RouterLink>
            </div>
          </template>
          <ElTable v-loading="loading" :data="recent" :show-header="false" empty-text="还没有报名">
            <ElTableColumn min-width="200">
              <template #default="{ row }">
                <div class="row-title" :title="row.companyOrPersonalName">{{ row.companyOrPersonalName }}</div>
                <div class="row-sub" :title="row.exhibitionName">{{ row.contactName }} · {{ row.exhibitionName }}</div>
              </template>
            </ElTableColumn>
            <ElTableColumn width="140" align="right">
              <template #default="{ row }">
                <ElTag :type="ContactProgressTagMap[row.contactProgress as ContactProgress]" size="small">
                  {{ ContactProgressMap[row.contactProgress as ContactProgress] }}
                </ElTag>
                <div class="row-sub">{{ row.createTime.slice(5, 16) }}</div>
              </template>
            </ElTableColumn>
          </ElTable>
        </ElCard>
      </ElCol>
    </ElRow>

    <ElCard shadow="never">
      <template #header>
        <div class="card-head"><span>官网内容</span></div>
      </template>
      <div class="content-grid">
        <RouterLink v-for="item in contentCounts" :key="item.label" :to="item.link" class="content-item">
          <ArtSvgIcon :icon="item.icon" class="text-xl" />
          <span class="label">{{ item.label }}</span>
          <span class="num">{{ item.count ?? '—' }}</span>
        </RouterLink>
      </div>
    </ElCard>
  </div>
</template>

<script setup lang="ts">
  import { listExhibition } from '@/api/exhibition'
  import { listRegistration } from '@/api/registration'
  import { listInformation } from '@/api/information'
  import { listCases } from '@/api/cases'
  import { listSubsidies } from '@/api/subsidies'
  import { listCarousel } from '@/api/carousel'
  import { listConsultant } from '@/api/consultant'
  import type { Exhibition } from '@/types/model/exhibition'
  import {
    ContactProgress,
    ContactProgressMap,
    ContactProgressTagMap,
    type Registration
  } from '@/types/model/registration'

  defineOptions({ name: 'Dashboard' })

  const router = useRouter()
  const now = new Date()
  const today = now.toLocaleDateString('sv-SE')
  const todayText = now.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric', weekday: 'long' })
  const greeting = computed(() => {
    const h = now.getHours()
    return h < 6 ? '夜深了' : h < 12 ? '上午好' : h < 18 ? '下午好' : '晚上好'
  })
  const daysLeft = (date: string) => Math.ceil((new Date(date).getTime() - new Date(today).getTime()) / 86400000)

  const quickAdds = [
    { label: '新增展会', path: '/exhibition/edit', icon: 'ri:calendar-event-line' },
    { label: '发布资讯', path: '/content/news/edit', icon: 'ri:newspaper-line' },
    { label: '新增案例', path: '/content/cases/edit', icon: 'ri:award-line' },
    { label: '新增补贴', path: '/content/policy/edit', icon: 'ri:money-cny-circle-line' }
  ]

  const loading = ref(true)
  const upcoming = ref<Exhibition[]>([])
  const recent = ref<Registration[]>([])
  const stats = reactive({
    pending: 0,
    upcoming: 0,
    registrations: 0,
    exhibitions: 0,
    news: undefined as number | undefined,
    cases: undefined as number | undefined,
    policies: undefined as number | undefined,
    carousels: undefined as number | undefined,
    consultants: undefined as number | undefined
  })

  const statCards = computed(() => [
    {
      title: '待联系的报名',
      count: stats.pending,
      description: '联系进度为「未联系」',
      icon: 'ri:user-follow-line',
      iconStyle: 'bg-[#c74e00]',
      link: { path: '/exhibition/registration', query: { contactProgress: ContactProgress.UNCONTACTED } }
    },
    {
      title: '未结束的展会',
      count: stats.upcoming,
      description: '进行中和即将开始',
      icon: 'ri:calendar-event-line',
      iconStyle: 'bg-[#2b2f8f]',
      link: '/exhibition/list'
    },
    {
      title: '报名总数',
      count: stats.registrations,
      description: '官网提交的全部报名',
      icon: 'ri:file-list-3-line',
      iconStyle: 'bg-[#13a8a8]',
      link: '/exhibition/registration'
    },
    {
      title: '展会总数',
      count: stats.exhibitions,
      description: '含已结束的展会',
      icon: 'ri:global-line',
      iconStyle: 'bg-[#7b61ff]',
      link: '/exhibition/list'
    }
  ])

  const contentCounts = computed(() => [
    { label: '市场资讯', count: stats.news, icon: 'ri:newspaper-line', link: '/content/news' },
    { label: '补贴政策', count: stats.policies, icon: 'ri:money-cny-circle-line', link: '/content/policy' },
    { label: '案例', count: stats.cases, icon: 'ri:award-line', link: '/content/cases' },
    { label: '首页轮播图', count: stats.carousels, icon: 'ri:image-line', link: '/content/carousel' },
    { label: '顾问', count: stats.consultants, icon: 'ri:customer-service-2-line', link: '/site/consultant' }
  ])

  const one = { pageNum: 1, pageSize: 1 }

  const load = async () => {
    loading.value = true
    const [pending, upcomingRes, recentRes, all, news, cases, policies, carousels, consultants] =
      await Promise.allSettled([
        listRegistration({ ...one, contactProgress: ContactProgress.UNCONTACTED }),
        // 未结束的按主推、开始日期排序，取前 20 条再按开始日期排出最近的
        listExhibition({ pageNum: 1, pageSize: 20, upcoming: true }),
        listRegistration({ pageNum: 1, pageSize: 6 }),
        listExhibition(one),
        listInformation(one),
        listCases(one),
        listSubsidies(one),
        listCarousel(one),
        listConsultant()
      ])
    const total = (r: PromiseSettledResult<{ total: number }>) => (r.status === 'fulfilled' ? r.value.total : undefined)

    stats.pending = total(pending) ?? 0
    stats.exhibitions = total(all) ?? 0
    stats.news = total(news)
    stats.cases = total(cases)
    stats.policies = total(policies)
    stats.carousels = total(carousels)
    stats.consultants = consultants.status === 'fulfilled' ? consultants.value.data.length : undefined
    if (upcomingRes.status === 'fulfilled') {
      stats.upcoming = upcomingRes.value.total
      upcoming.value = [...upcomingRes.value.rows].sort((a, b) => a.startDate.localeCompare(b.startDate)).slice(0, 6)
    }
    if (recentRes.status === 'fulfilled') {
      stats.registrations = recentRes.value.total
      recent.value = recentRes.value.rows
    }
    loading.value = false
  }

  onMounted(load)
</script>

<style scoped lang="scss">
  .welcome {
    display: flex;
    flex-wrap: wrap;
    gap: 16px;
    align-items: center;
    justify-content: space-between;
    padding: 20px 24px;

    h2 {
      font-size: 20px;
      font-weight: 600;
      color: var(--art-gray-900);
    }

    p {
      margin-top: 6px;
      font-size: 14px;
      color: var(--art-gray-600);

      b {
        color: #c74e00;
      }
    }

    .quick {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;

      .el-button + .el-button {
        margin-left: 0;
      }
    }
  }

  .card-head {
    display: flex;
    align-items: center;
    justify-content: space-between;
    font-weight: 500;

    .more {
      font-size: 13px;
      font-weight: 400;
      color: var(--art-gray-500);

      &:hover {
        color: var(--el-color-primary);
      }
    }
  }

  .date {
    font-size: 13px;
    font-variant-numeric: tabular-nums;
    color: var(--art-gray-700);
  }

  .content-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
    gap: 12px;
  }

  .content-item {
    display: flex;
    gap: 10px;
    align-items: center;
    padding: 14px 16px;
    color: var(--art-gray-700);
    border: 1px solid var(--art-card-border);
    border-radius: 10px;
    transition: border-color 0.2s;

    &:hover {
      border-color: var(--el-color-primary);
    }

    .label {
      flex: 1;
    }

    .num {
      font-size: 20px;
      font-weight: 600;
      color: var(--art-gray-900);
    }
  }
</style>
