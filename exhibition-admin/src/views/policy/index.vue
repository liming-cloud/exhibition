<!-- 补贴政策列表 -->
<template>
  <div class="art-full-height">
    <ArtSearchBar
      v-model="searchForm"
      :items="searchItems"
      :show-expand="false"
      @search="handleSearch"
      @reset="resetSearchParams"
    />
    <ElCard class="art-table-card" shadow="never">
      <ArtTableHeader :loading="loading" layout="refresh,size,fullscreen" @refresh="refreshData">
        <template #left>
          <ElButton type="primary" @click="router.push('/content/policy/edit')">
            <ArtSvgIcon icon="ri:add-line" class="mr-1" />新增补贴
          </ElButton>
        </template>
      </ArtTableHeader>
      <ArtTable
        :loading="loading"
        :data="data"
        :pagination="pagination"
        empty-text="还没有补贴政策，点击「新增补贴」添加"
        @pagination:size-change="handleSizeChange"
        @pagination:current-change="handleCurrentChange"
      >
        <ElTableColumn label="补贴" min-width="360">
          <template #default="{ row }">
            <RouterLink :to="`/content/policy/edit/${row.id}`" class="row-title" :title="row.title">{{ row.title }}</RouterLink>
            <div class="row-sub" :title="row.summary">{{ row.summary }}</div>
          </template>
        </ElTableColumn>
        <ElTableColumn label="补贴金额" width="130" align="right">
          <template #default="{ row }">{{ formatMoney(row.price) }}</template>
        </ElTableColumn>
        <ElTableColumn label="申报时间" width="210">
          <template #default="{ row }">{{ row.startTime?.slice(0, 10) }} ~ {{ row.endTime?.slice(0, 10) }}</template>
        </ElTableColumn>
        <ElTableColumn label="状态" width="90" align="center">
          <template #default="{ row }">
            <ElTag :type="phase(row).type" effect="plain">{{ phase(row).text }}</ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn label="操作" width="130" fixed="right" align="center">
          <template #default="{ row }">
            <ArtButtonTable type="edit" @click="router.push(`/content/policy/edit/${row.id}`)" />
            <ArtButtonTable type="delete" @click="handleDelete(row)" />
          </template>
        </ElTableColumn>
      </ArtTable>
    </ElCard>
  </div>
</template>

<script setup lang="ts">
  import { ElMessage } from 'element-plus'
  import { useTable } from '@/hooks/core/useTable'
  import { useRefreshOnActivated } from '@/hooks/business/useRefreshOnActivated'
  import { deleteSubsidies, listSubsidies } from '@/api/subsidies'
  import { confirmDanger } from '@/utils/confirm'
  import type { Subsidies } from '@/types/model/subsidies'

  defineOptions({ name: 'Policy' })

  const router = useRouter()

  const searchForm = ref<Record<string, any>>({ title: undefined })
  const searchItems = [
    { key: 'title', label: '标题', type: 'input', props: { placeholder: '输入标题关键词', clearable: true } }
  ]

  const {
    data,
    loading,
    pagination,
    searchParams,
    getData,
    resetSearchParams,
    refreshData,
    refreshRemove,
    handleSizeChange,
    handleCurrentChange
  } = useTable({ core: { apiFn: listSubsidies, apiParams: { pageNum: 1, pageSize: 20 } } })

  useRefreshOnActivated(refreshData)

  const handleSearch = (params: Record<string, any>) => {
    Object.assign(searchParams, params)
    getData()
  }

  const formatMoney = (price: number) => `¥${Number(price).toLocaleString('zh-CN')}`

  const phase = (row: Subsidies) => {
    const now = new Date().toLocaleString('sv-SE')
    if (row.endTime < now) return { type: 'info' as const, text: '已截止' }
    if (row.startTime > now) return { type: 'primary' as const, text: '未开始' }
    return { type: 'success' as const, text: '申报中' }
  }

  const handleDelete = async (row: Subsidies) => {
    if (!(await confirmDanger(`确定删除「${row.title}」吗？删除后官网不再显示。`, '删除补贴'))) return
    await deleteSubsidies(row.id!)
    ElMessage.success('已删除')
    refreshRemove()
  }
</script>
