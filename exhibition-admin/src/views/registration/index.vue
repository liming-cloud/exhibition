<!-- 报名管理：列表 + 详情抽屉，联系进度可直接在列表里改 -->
<template>
  <div class="art-full-height">
    <ArtSearchBar
      ref="searchBarRef"
      v-model="searchForm"
      :items="searchItems"
      :show-expand="false"
      @search="handleSearch"
      @reset="resetSearchParams"
    />
    <ElCard class="art-table-card" shadow="never">
      <ArtTableHeader :loading="loading" layout="refresh,size,fullscreen" @refresh="refreshData">
        <template #left>
          <span class="list-tip !ml-0">官网提交的报名，新的在前；联系后在「联系进度」里更新</span>
        </template>
      </ArtTableHeader>
      <ArtTable
        :loading="loading"
        :data="data"
        :pagination="pagination"
        empty-text="没有符合条件的报名"
        @pagination:size-change="handleSizeChange"
        @pagination:current-change="handleCurrentChange"
      >
        <ElTableColumn label="报名时间" width="150">
          <template #default="{ row }">{{ row.createTime?.slice(0, 16) }}</template>
        </ElTableColumn>
        <ElTableColumn label="公司 / 个人" min-width="200">
          <template #default="{ row }">
            <a class="row-title c-p" :title="row.companyOrPersonalName" @click="openDetail(row)">{{ row.companyOrPersonalName }}</a>
          </template>
        </ElTableColumn>
        <ElTableColumn label="联系人" width="170">
          <template #default="{ row }">
            <div>{{ row.contactName }}</div>
            <div class="row-sub">{{ row.contactPhone }}</div>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="exhibitionName" label="报名展会" min-width="240" show-overflow-tooltip />
        <ElTableColumn label="联系进度" width="130">
          <template #default="{ row }">
            <ElSelect
              :model-value="row.contactProgress"
              size="small"
              class="progress-select"
              :class="`is-${row.contactProgress.toLowerCase()}`"
              @change="(v: ContactProgress) => changeProgress(row, v)"
            >
              <ElOption v-for="(label, value) in ContactProgressMap" :key="value" :label="label" :value="value" />
            </ElSelect>
          </template>
        </ElTableColumn>
        <ElTableColumn label="操作" width="130" fixed="right" align="center">
          <template #default="{ row }">
            <ArtButtonTable type="view" @click="openDetail(row)" />
            <ArtButtonTable type="delete" @click="handleDelete(row)" />
          </template>
        </ElTableColumn>
      </ArtTable>
    </ElCard>

    <ElDrawer v-model="drawerVisible" title="报名详情" size="440px">
      <template v-if="current">
        <ElDescriptions :column="1" border>
          <ElDescriptionsItem label="公司 / 个人">{{ current.companyOrPersonalName }}</ElDescriptionsItem>
          <ElDescriptionsItem label="联系人">{{ current.contactName }}</ElDescriptionsItem>
          <ElDescriptionsItem label="联系电话">
            <a :href="`tel:${current.contactPhone}`" class="text-theme">{{ current.contactPhone }}</a>
          </ElDescriptionsItem>
          <ElDescriptionsItem label="报名展会">{{ current.exhibitionName }}</ElDescriptionsItem>
          <ElDescriptionsItem label="报名时间">{{ current.createTime }}</ElDescriptionsItem>
          <ElDescriptionsItem label="最后更新">{{ current.updateTime }}</ElDescriptionsItem>
        </ElDescriptions>
        <div class="mt-6">
          <p class="mb-2 text-sm text-g-600">联系进度</p>
          <ElRadioGroup :model-value="current.contactProgress" @change="(v) => changeProgress(current!, v as ContactProgress)">
            <ElRadioButton v-for="(label, value) in ContactProgressMap" :key="value" :value="value">{{ label }}</ElRadioButton>
          </ElRadioGroup>
        </div>
      </template>
      <template #footer>
        <ElButton type="danger" plain @click="current && handleDelete(current)">删除这条报名</ElButton>
      </template>
    </ElDrawer>
  </div>
</template>

<script setup lang="ts">
  import { ElMessage } from 'element-plus'
  import { useTable } from '@/hooks/core/useTable'
  import { useRefreshOnActivated } from '@/hooks/business/useRefreshOnActivated'
  import { delRegistration, listRegistration, updateProgress } from '@/api/registration'
  import { listExhibition } from '@/api/exhibition'
  import { confirmDanger } from '@/utils/confirm'
  import { ContactProgress, ContactProgressMap, type Registration } from '@/types/model/registration'

  defineOptions({ name: 'Registration' })

  const route = useRoute()

  // 展会从列表里选（按名称模糊匹配）
  const exhibitionOptions = ref<{ label: string; value: string }[]>([])
  listExhibition({ pageNum: 1, pageSize: 100 }).then((res) => {
    exhibitionOptions.value = res.rows.map((e) => ({ label: e.name, value: e.name }))
  })

  const searchForm = ref<Record<string, any>>({
    exhibitionName: undefined,
    contactName: undefined,
    contactProgress: route.query.contactProgress
  })
  const searchItems = computed(() => [
    {
      key: 'exhibitionName',
      label: '报名展会',
      type: 'select',
      span: 8,
      props: { placeholder: '全部展会，可输入搜索', clearable: true, filterable: true, options: exhibitionOptions.value }
    },
    { key: 'contactName', label: '联系人', type: 'input', props: { placeholder: '输入姓名', clearable: true } },
    {
      key: 'contactProgress',
      label: '联系进度',
      type: 'select',
      props: {
        placeholder: '全部',
        clearable: true,
        options: Object.entries(ContactProgressMap).map(([value, label]) => ({ value, label }))
      }
    }
  ])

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
  } = useTable({
    core: {
      apiFn: listRegistration,
      apiParams: { pageNum: 1, pageSize: 20, contactProgress: route.query.contactProgress as ContactProgress | undefined }
    }
  })

  useRefreshOnActivated(refreshData)

  const handleSearch = (params: Record<string, any>) => {
    Object.assign(searchParams, { exhibitionName: undefined, contactName: undefined, contactProgress: undefined }, params)
    getData()
  }

  // 从概览「待联系的报名」点进来：带上进度筛选
  watch(
    () => route.query.contactProgress,
    (progress) => {
      if (route.name !== 'Registration' || !progress) return
      searchForm.value = { ...searchForm.value, contactProgress: progress }
      handleSearch(searchForm.value)
    }
  )

  const changeProgress = async (row: Registration, progress: ContactProgress) => {
    await updateProgress(row.id, progress)
    row.contactProgress = progress
    ElMessage.success(`已改为「${ContactProgressMap[progress]}」`)
  }

  const drawerVisible = ref(false)
  const current = ref<Registration>()
  const openDetail = (row: Registration) => {
    current.value = row
    drawerVisible.value = true
  }

  const handleDelete = async (row: Registration) => {
    const ok = await confirmDanger(
      `确定删除「${row.companyOrPersonalName}」对「${row.exhibitionName}」的报名吗？删除后无法恢复。`,
      '删除报名'
    )
    if (!ok) return
    await delRegistration(row.id)
    ElMessage.success('已删除')
    drawerVisible.value = false
    refreshRemove()
  }
</script>

<style scoped lang="scss">
  .progress-select {
    width: 100px;

    // 用颜色区分进度
    &.is-uncontacted :deep(.el-select__wrapper) {
      background: #fef6f0;
      box-shadow: 0 0 0 1px #f5b78e inset;
    }

    &.is-closed :deep(.el-select__wrapper) {
      background: var(--el-color-success-light-9);
    }

    &.is-cancelled :deep(.el-select__wrapper) {
      background: var(--art-gray-200);
    }
  }
</style>
