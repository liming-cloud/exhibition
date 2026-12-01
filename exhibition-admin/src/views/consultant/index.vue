<!-- 顾问：官网联系我们、关于我们、展会详情显示的联系人 -->
<template>
  <div class="art-full-height">
    <ElCard class="art-table-card" shadow="never">
      <ArtTableHeader :loading="loading" layout="refresh,size,fullscreen" @refresh="load">
        <template #left>
          <ElButton type="primary" @click="openDialog()">
            <ArtSvgIcon icon="ri:add-line" class="mr-1" />新增顾问
          </ElButton>
          <span class="list-tip">官网按排序从小到大显示</span>
        </template>
      </ArtTableHeader>
      <ArtTable :loading="loading" :data="list" empty-text="还没有顾问，点击「新增顾问」添加">
        <ElTableColumn label="顾问" min-width="200">
          <template #default="{ row }">
            <div class="flex-c gap-3">
              <ElAvatar :size="36" class="consultant-avatar">{{ row.name.charAt(0) }}</ElAvatar>
              <div class="min-w-0">
                <div class="row-title">{{ row.name }}</div>
                <div class="row-sub">{{ row.title }}</div>
              </div>
            </div>
          </template>
        </ElTableColumn>
        <ElTableColumn label="负责大洲" min-width="180">
          <template #default="{ row }">
            <template v-if="row.continents?.length">
              <ElTag v-for="code in row.continents" :key="code" class="mr-1" disable-transitions>
                {{ continentName(code) }}
              </ElTag>
            </template>
            <span v-else class="row-sub">通用</span>
          </template>
        </ElTableColumn>
        <ElTableColumn prop="phone" label="电话" min-width="150" />
        <ElTableColumn label="微信" min-width="150">
          <template #default="{ row }">{{ row.wechat || '—' }}</template>
        </ElTableColumn>
        <ElTableColumn prop="sort" label="排序" width="80" align="center" />
        <ElTableColumn label="操作" width="130" fixed="right" align="center">
          <template #default="{ row }">
            <ArtButtonTable type="edit" @click="openDialog(row)" />
            <ArtButtonTable type="delete" @click="handleDelete(row)" />
          </template>
        </ElTableColumn>
      </ArtTable>
    </ElCard>

    <ElDialog v-model="dialogVisible" :title="form.id ? '编辑顾问' : '新增顾问'" width="520px" @closed="formRef?.clearValidate()">
      <ElForm ref="formRef" :model="form" :rules="rules" label-width="80px">
        <ElFormItem label="姓名" prop="name">
          <ElInput v-model="form.name" maxlength="50" placeholder="如：王经理" />
        </ElFormItem>
        <ElFormItem label="负责区域" prop="title">
          <ElAutocomplete
            v-model="form.title"
            :fetch-suggestions="suggestRegions"
            maxlength="50"
            placeholder="如：欧洲展会顾问"
            class="w-full"
          />
        </ElFormItem>
        <ElFormItem label="负责大洲" prop="continents">
          <div class="w-full">
            <ElSelect v-model="form.continents" multiple clearable placeholder="不选为通用顾问" class="w-full">
              <ElOption v-for="c in continents" :key="c.code" :label="c.name" :value="c.code" />
            </ElSelect>
            <p class="form-tip">官网展会详情显示展会所在大洲的顾问（按排序前 2 位）；没有对应顾问时显示通用顾问</p>
          </div>
        </ElFormItem>
        <ElFormItem label="电话" prop="phone">
          <ElInput v-model="form.phone" maxlength="30" placeholder="手机或座机" />
        </ElFormItem>
        <ElFormItem label="微信" prop="wechat">
          <ElInput v-model="form.wechat" maxlength="50" placeholder="选填" />
        </ElFormItem>
        <ElFormItem label="排序" prop="sort">
          <ElInputNumber v-model="form.sort" :min="0" :max="999" controls-position="right" />
        </ElFormItem>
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
  import { addConsultant, delConsultant, listConsultant, updateConsultant } from '@/api/consultant'
  import { confirmDanger } from '@/utils/confirm'
  import type { Consultant } from '@/types/model/consultant'
  import { useGlobalAreas } from '@/hooks/business/useGlobalAreas'

  defineOptions({ name: 'Consultant' })

  const loading = ref(false)
  const list = ref<Consultant[]>([])

  const load = async () => {
    loading.value = true
    try {
      list.value = (await listConsultant()).data
    } finally {
      loading.value = false
    }
  }
  onMounted(load)

  // 大洲选项来自全球区域表，去重后按首次出现顺序
  const { areas } = useGlobalAreas()
  const continents = computed(() =>
    areas.value
      .filter((a, i, all) => a.continentCode && all.findIndex((x) => x.continentCode === a.continentCode) === i)
      .map((a) => ({ code: a.continentCode, name: a.continentName }))
  )
  const continentName = (code: string) => continents.value.find((c) => c.code === code)?.name ?? code

  // 负责区域：给出常用写法，也可自己填
  const regions = ['欧洲', '中东/非洲', '亚太', '美洲', '东南亚', '俄罗斯/中亚'].map((r) => `${r}展会顾问`)
  const suggestRegions = (query: string, cb: (items: { value: string }[]) => void) =>
    cb(regions.filter((r) => !query || r.includes(query)).map((value) => ({ value })))

  const dialogVisible = ref(false)
  const saving = ref(false)
  const formRef = ref<FormInstance>()
  const emptyForm = (): Consultant => ({ name: '', title: '', phone: '', wechat: '', continents: [], sort: 0 })
  const form = reactive<Consultant>(emptyForm())

  const rules: FormRules = {
    name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
    title: [{ required: true, message: '请输入负责区域', trigger: 'blur' }],
    phone: [{ required: true, message: '请输入电话', trigger: 'blur' }]
  }

  const openDialog = (row?: Consultant) => {
    Object.assign(form, emptyForm(), { id: undefined }, row ?? { sort: list.value.length + 1 })
    form.continents = [...(row?.continents ?? [])]
    dialogVisible.value = true
  }

  const submit = async () => {
    if (!(await formRef.value?.validate().catch(() => false))) return
    saving.value = true
    try {
      const body = {
        name: form.name.trim(),
        title: form.title.trim(),
        phone: form.phone.trim(),
        wechat: form.wechat?.trim() || null,
        continents: form.continents?.length ? form.continents : null,
        sort: form.sort
      }
      await (form.id ? updateConsultant(form.id, body) : addConsultant(body))
      ElMessage.success('保存成功')
      dialogVisible.value = false
      load()
    } finally {
      saving.value = false
    }
  }

  const handleDelete = async (row: Consultant) => {
    if (!(await confirmDanger(`确定删除顾问「${row.name}」吗？官网将不再显示其联系方式。`, '删除顾问'))) return
    await delConsultant(row.id!)
    ElMessage.success('已删除')
    load()
  }
</script>

<style scoped>
  .consultant-avatar {
    color: #fff;
    background: #2b2f8f;
  }
</style>
