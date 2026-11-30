<!-- 展会列表 -->
<template>
  <div class="art-full-height">
    <ArtSearchBar
      v-model="searchForm"
      :items="searchItems"
      :show-expand="false"
      @search="handleSearch"
      @reset="handleReset"
    />
    <ElCard class="art-table-card" shadow="never">
      <ArtTableHeader :loading="loading" layout="refresh,size,fullscreen" @refresh="refreshData">
        <template #left>
          <ElButton type="primary" @click="router.push('/exhibition/edit')">
            <ArtSvgIcon icon="ri:add-line" class="mr-1" />新增展会
          </ElButton>
          <span class="list-tip">未结束的展会排在前面，主推的最靠前</span>
        </template>
      </ArtTableHeader>
      <ArtTable
        :loading="loading"
        :data="data"
        :pagination="pagination"
        empty-text="还没有展会，点击「新增展会」添加"
        @pagination:size-change="handleSizeChange"
        @pagination:current-change="handleCurrentChange"
      >
        <ElTableColumn label="展会" min-width="320">
          <template #default="{ row }">
            <div class="flex-c gap-3 min-w-0">
              <ElImage v-if="row.coverUrl" :src="getImageUrl(row.coverUrl)" fit="cover" class="thumb" />
              <div v-else class="thumb thumb-empty"><ArtSvgIcon icon="ri:image-line" /></div>
              <div class="min-w-0">
                <RouterLink :to="`/exhibition/edit/${row.id}`" class="row-title" :title="row.name">
                  {{ row.name }}
                </RouterLink>
                <div class="row-sub" :title="row.location">{{ row.location }}</div>
              </div>
            </div>
          </template>
        </ElTableColumn>
        <ElTableColumn label="类型" width="96" align="center">
          <template #default="{ row }">
            <ElTag :type="typeTag(row.exhibitionType)" effect="light">{{ ExhibitionTypeMap[row.exhibitionType as ExhibitionType] }}</ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="countryName" label="国家" width="110" show-overflow-tooltip />
        <ElTableColumn label="展会日期" width="220">
          <template #default="{ row }">{{ dateText(row) }}</template>
        </ElTableColumn>
        <ElTableColumn label="状态" width="110" align="center">
          <template #default="{ row }">
            <ElTag v-if="row.endDate < today" type="info" effect="plain">已结束</ElTag>
            <template v-else>
              <ElTag v-if="row.featured" type="warning" effect="dark" class="mr-1">主推</ElTag>
              <ElTag v-if="row.startDate <= today" type="success" effect="plain">进行中</ElTag>
              <ElTag v-else-if="!row.featured" effect="plain">未开始</ElTag>
            </template>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="sort" label="排序" width="70" align="center" />
        <ElTableColumn label="操作" width="130" fixed="right" align="center">
          <template #default="{ row }">
            <ArtButtonTable type="edit" @click="router.push(`/exhibition/edit/${row.id}`)" />
            <ArtButtonTable type="delete" @click="handleDelete(row)" />
          </template>
        </ElTableColumn>
      </ArtTable>
    </ElCard>
  </div>
</template>

<script setup lang="ts">
  import { ElMessage } from 'element-plus'
  import { confirmDanger } from '@/utils/confirm'
  import { useTable } from '@/hooks/core/useTable'
  import { useRefreshOnActivated } from '@/hooks/business/useRefreshOnActivated'
  import { delExhibition, listExhibition } from '@/api/exhibition'
  import { getImageUrl } from '@/utils/request'
  import { type Exhibition, ExhibitionType, ExhibitionTypeMap } from '@/types/model/exhibition'
  import CountrySelect from '@/components/business/country-select/index.vue'

  defineOptions({ name: 'Exhibition' })

  const router = useRouter()
  const today = new Date().toLocaleDateString('sv-SE')

  const searchForm = ref<Record<string, any>>({ name: undefined, type: undefined, country: undefined })
  const searchItems = [
    { key: 'name', label: '展会名称', type: 'input', props: { placeholder: '输入名称关键词', clearable: true } },
    {
      key: 'type',
      label: '展会类型',
      type: 'select',
      props: {
        placeholder: '全部类型',
        clearable: true,
        options: Object.entries(ExhibitionTypeMap).map(([value, label]) => ({ value, label }))
      }
    },
    { key: 'country', label: '国家', render: CountrySelect, props: { placeholder: '全部国家' } }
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
  } = useTable({ core: { apiFn: listExhibition, apiParams: { pageNum: 1, pageSize: 20 } } })

  useRefreshOnActivated(refreshData)

  const handleSearch = (params: Record<string, any>) => {
    Object.assign(searchParams, params)
    getData()
  }
  const handleReset = () => resetSearchParams()

  const dateText = (row: Exhibition) =>
    row.startDate === row.endDate ? row.startDate : `${row.startDate} ~ ${row.endDate}`

  const typeTag = (type: ExhibitionType) =>
    ({ ENERGY: 'success', ELEVATOR: 'primary', MEDICAL: 'danger' }) [type] as 'success' | 'primary' | 'danger'

  const handleDelete = async (row: Exhibition) => {
    const ok = await confirmDanger(
      `确定删除展会「${row.name}」吗？删除后官网不再显示，已有的报名记录保留。`,
      '删除展会'
    )
    if (!ok) return
    await delExhibition(row.id)
    ElMessage.success('已删除')
    refreshRemove()
  }
</script>
