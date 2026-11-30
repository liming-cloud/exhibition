<!-- 首页轮播图：列表 + 弹窗编辑 -->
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
          <ElButton type="primary" @click="openDialog()">
            <ArtSvgIcon icon="ri:add-line" class="mr-1" />新增轮播图
          </ElButton>
          <span class="list-tip">官网首页按排序从小到大轮播，只显示「显示」状态的</span>
        </template>
      </ArtTableHeader>
      <ArtTable
        :loading="loading"
        :data="data"
        :pagination="pagination"
        empty-text="还没有轮播图，点击「新增轮播图」添加"
        @pagination:size-change="handleSizeChange"
        @pagination:current-change="handleCurrentChange"
      >
        <ElTableColumn label="图片" width="200">
          <template #default="{ row }">
            <ElImage
              :src="getImageUrl(row.imageUrl)"
              :preview-src-list="[getImageUrl(row.imageUrl)]"
              preview-teleported
              fit="cover"
              class="banner-thumb"
            />
          </template>
        </ElTableColumn>
        <ElTableColumn label="标题 / 链接" min-width="280">
          <template #default="{ row }">
            <div class="row-title" :title="row.title">{{ row.title }}</div>
            <div class="row-sub" :title="row.link">{{ row.link }}</div>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="sort" label="排序" width="80" align="center" />
        <ElTableColumn label="状态" width="90" align="center">
          <template #default="{ row }">
            <ElTag :type="row.status === 1 ? 'success' : 'info'" effect="plain">{{ row.status === 1 ? '显示' : '隐藏' }}</ElTag>
          </template>
        </ElTableColumn>
        <ElTableColumn label="操作" width="130" fixed="right" align="center">
          <template #default="{ row }">
            <ArtButtonTable type="edit" @click="openDialog(row)" />
            <ArtButtonTable type="delete" @click="handleDelete(row)" />
          </template>
        </ElTableColumn>
      </ArtTable>
    </ElCard>

    <ElDialog v-model="dialogVisible" :title="form.id ? '编辑轮播图' : '新增轮播图'" width="640px" @closed="formRef?.clearValidate()">
      <ElForm ref="formRef" :model="form" :rules="rules" label-width="80px">
        <ElFormItem label="图片" prop="imageUrl">
          <ImageUpload v-model="form.imageUrl" :removable="false" width="400px" height="160px" tip="建议 1920×600 横图" />
        </ElFormItem>
        <ElFormItem label="标题" prop="title">
          <ElInput v-model="form.title" maxlength="255" show-word-limit placeholder="显示在图片上的文字" />
        </ElFormItem>
        <ElFormItem label="链接" prop="link">
          <div class="w-full">
            <ElInput v-model="form.link" maxlength="255" placeholder="点击图片打开的页面，如 /exhibitions/1 或 https://…" />
            <ElSelect
              v-model="linkPick"
              filterable
              placeholder="或从官网页面、展会中选择"
              class="w-full mt-2"
              @change="(v: string) => (form.link = v)"
            >
              <ElOptionGroup label="官网页面">
                <ElOption v-for="p in sitePages" :key="p.value" :label="p.label" :value="p.value" />
              </ElOptionGroup>
              <ElOptionGroup label="展会详情">
                <ElOption v-for="e in exhibitions" :key="e.id" :label="e.name" :value="`/exhibitions/${e.id}`" />
              </ElOptionGroup>
            </ElSelect>
          </div>
        </ElFormItem>
        <ElRow>
          <ElCol :span="12">
            <ElFormItem label="排序" prop="sort">
              <ElInputNumber v-model="form.sort" :min="0" :max="999" controls-position="right" />
            </ElFormItem>
          </ElCol>
          <ElCol :span="12">
            <ElFormItem label="状态" prop="status">
              <ElRadioGroup v-model="form.status">
                <ElRadio :value="1">显示</ElRadio>
                <ElRadio :value="0">隐藏</ElRadio>
              </ElRadioGroup>
            </ElFormItem>
          </ElCol>
        </ElRow>
      </ElForm>
      <template #footer>
        <ElButton @click="dialogVisible = false">取消</ElButton>
        <ElButton type="primary" :loading="saving" @click="submit">保存</ElButton>
      </template>
    </ElDialog>
  </div>
</template>

<script setup lang="ts">
  import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
  import { useTable } from '@/hooks/core/useTable'
  import { addCarousel, delCarousel, listCarousel, updateCarousel } from '@/api/carousel'
  import { listExhibition } from '@/api/exhibition'
  import { getImageUrl } from '@/utils/request'
  import { confirmDanger } from '@/utils/confirm'
  import type { Carousel } from '@/types/model/carousel'
  import type { Exhibition } from '@/types/model/exhibition'
  import ImageUpload from '@/components/business/image-upload/index.vue'

  defineOptions({ name: 'Carousel' })

  const searchForm = ref<Record<string, any>>({ title: undefined, status: undefined })
  const searchItems = [
    { key: 'title', label: '标题', type: 'input', props: { placeholder: '输入标题关键词', clearable: true } },
    {
      key: 'status',
      label: '状态',
      type: 'select',
      props: {
        placeholder: '全部',
        clearable: true,
        options: [
          { value: 1, label: '显示' },
          { value: 0, label: '隐藏' }
        ]
      }
    }
  ]

  const {
    data,
    loading,
    pagination,
    searchParams,
    getData,
    resetSearchParams,
    refreshData,
    refreshCreate,
    refreshUpdate,
    refreshRemove,
    handleSizeChange,
    handleCurrentChange
  } = useTable({ core: { apiFn: listCarousel, apiParams: { pageNum: 1, pageSize: 20 } } })

  const handleSearch = (params: Record<string, any>) => {
    Object.assign(searchParams, params)
    getData()
  }

  // 链接可从官网页面和未结束的展会里选
  const sitePages = [
    { label: '首页', value: '/' },
    { label: '展会列表', value: '/exhibitions' },
    { label: '市场简讯', value: '/news' },
    { label: '成功案例', value: '/cases' },
    { label: '补贴政策', value: '/subsidies' },
    { label: '关于我们', value: '/about' },
    { label: '联系我们', value: '/contact' }
  ]
  const exhibitions = ref<Exhibition[]>([])
  const linkPick = ref('')

  const dialogVisible = ref(false)
  const saving = ref(false)
  const formRef = ref<FormInstance>()
  const emptyForm = (): Carousel => ({ title: '', imageUrl: '', link: '', sort: 0, status: 1 })
  const form = reactive<Carousel>(emptyForm())

  const rules: FormRules = {
    imageUrl: [{ required: true, message: '请上传图片', trigger: 'change' }],
    title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
    link: [{ required: true, message: '请填写或选择链接', trigger: 'change' }]
  }

  const openDialog = (row?: Carousel) => {
    Object.assign(form, emptyForm(), { id: undefined }, row ?? {})
    linkPick.value = ''
    dialogVisible.value = true
    if (!exhibitions.value.length) {
      listExhibition({ pageNum: 1, pageSize: 100, upcoming: true }).then((res) => (exhibitions.value = res.rows))
    }
  }

  const submit = async () => {
    if (!(await formRef.value?.validate().catch(() => false))) return
    saving.value = true
    try {
      const body = {
        title: form.title.trim(),
        imageUrl: form.imageUrl,
        link: form.link.trim(),
        sort: form.sort,
        status: form.status
      }
      if (form.id) {
        await updateCarousel(form.id, body)
        refreshUpdate()
      } else {
        await addCarousel(body)
        refreshCreate()
      }
      ElMessage.success('保存成功')
      dialogVisible.value = false
    } finally {
      saving.value = false
    }
  }

  const handleDelete = async (row: Carousel) => {
    if (!(await confirmDanger(`确定删除轮播图「${row.title}」吗？`, '删除轮播图'))) return
    await delCarousel(row.id!)
    ElMessage.success('已删除')
    refreshRemove()
  }
</script>

<style scoped>
  .banner-thumb {
    width: 160px;
    height: 56px;
    border-radius: 6px;
  }
</style>
