<!-- 图文列表（市场资讯、案例共用）：按标题搜索，封面 + 标题 + 摘要 -->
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
          <ElButton type="primary" @click="router.push(editPath)">
            <ArtSvgIcon icon="ri:add-line" class="mr-1" />新增{{ label }}
          </ElButton>
          <span class="list-tip">新发布的排在前面</span>
        </template>
      </ArtTableHeader>
      <ArtTable
        :loading="loading"
        :data="data"
        :pagination="pagination"
        :empty-text="`还没有${label}，点击「新增${label}」添加`"
        @pagination:size-change="handleSizeChange"
        @pagination:current-change="handleCurrentChange"
      >
        <ElTableColumn :label="label" min-width="420">
          <template #default="{ row }">
            <div class="flex-c gap-3 min-w-0">
              <ElImage :src="getImageUrl(row.coverUrl)" fit="cover" class="thumb" />
              <div class="min-w-0">
                <RouterLink :to="`${editPath}/${row.id}`" class="row-title" :title="row.title">{{ row.title }}</RouterLink>
                <div class="row-sub" :title="row.summary">{{ row.summary || '（无正文摘要）' }}</div>
              </div>
            </div>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="createTime" label="发布时间" width="170" />
        <ElTableColumn label="操作" width="130" fixed="right" align="center">
          <template #default="{ row }">
            <ArtButtonTable type="edit" @click="router.push(`${editPath}/${row.id}`)" />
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
  import { getImageUrl } from '@/utils/request'
  import { confirmDanger } from '@/utils/confirm'
  import type { TableDataInfo } from '@/types/model/common'

  defineOptions({ name: 'ArticleList' })

  interface ArticleRow {
    id: number
    title: string
    coverUrl: string
    summary?: string
    createTime?: string
  }

  const props = defineProps<{
    /** 如「市场资讯」「案例」 */
    label: string
    /** 编辑页路径，新增不带 id */
    editPath: string
    list: (query: { pageNum: number; pageSize: number; title?: string }) => Promise<TableDataInfo<any>>
    remove: (id: number) => Promise<unknown>
  }>()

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
  } = useTable({ core: { apiFn: props.list, apiParams: { pageNum: 1, pageSize: 20 } } })

  useRefreshOnActivated(refreshData)

  const handleSearch = (params: Record<string, any>) => {
    Object.assign(searchParams, params)
    getData()
  }

  const handleDelete = async (row: ArticleRow) => {
    if (!(await confirmDanger(`确定删除「${row.title}」吗？删除后官网不再显示。`, `删除${props.label}`))) return
    await props.remove(row.id)
    ElMessage.success('已删除')
    refreshRemove()
  }
</script>
