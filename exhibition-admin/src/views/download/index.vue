<!-- 资料下载：官网首页、展会列表、展会详情、页脚提供下载（如全球海外项目表）；停用后官网不显示入口 -->
<template>
  <div class="art-full-height">
    <ElCard class="art-table-card" shadow="never">
      <ArtTableHeader :loading="loading" layout="refresh,size,fullscreen" @refresh="load">
        <template #left>
          <ElButton type="primary" @click="openDialog()">
            <ArtSvgIcon icon="ri:upload-2-line" class="mr-1" />上传资料
          </ElButton>
          <span class="list-tip">只收 xlsx、xls、pdf，10MB 以内；官网按排序从小到大显示启用的文件</span>
        </template>
      </ArtTableHeader>
      <ArtTable :loading="loading" :data="list" empty-text="还没有资料，点击「上传资料」添加">
        <ElTableColumn label="显示名" min-width="240">
          <template #default="{ row }">
            <div class="min-w-0">
              <div class="row-title">{{ row.name }}.{{ ext(row.filePath) }}</div>
              <div class="row-sub truncate" :title="row.originalName">上传文件：{{ row.originalName }}</div>
            </div>
          </template>
        </ElTableColumn>
        <ElTableColumn label="大小" width="100">
          <template #default="{ row }">{{ formatSize(row.fileSize) }}</template>
        </ElTableColumn>
        <ElTableColumn prop="updateTime" label="更新时间" width="170" />
        <ElTableColumn prop="sort" label="排序" width="80" align="center" />
        <ElTableColumn label="官网显示" width="100" align="center">
          <template #default="{ row }">
            <ElSwitch :model-value="row.enabled" :loading="row.id === switching" @change="toggle(row)" />
          </template>
        </ElTableColumn>
        <ElTableColumn label="操作" width="160" fixed="right" align="center">
          <template #default="{ row }">
            <ArtButtonTable type="edit" @click="openDialog(row)" />
            <ElUpload
              :show-file-list="false"
              :accept="ACCEPT"
              :before-upload="(file: File) => beforeReplace(row, file)"
              :http-request="({ file }) => replace(row, file)"
              class="inline-block ml-2"
            >
              <ElButton link type="primary" :loading="row.id === replacing">替换文件</ElButton>
            </ElUpload>
          </template>
        </ElTableColumn>
      </ArtTable>
    </ElCard>

    <ElDialog v-model="dialogVisible" :title="form.id ? '编辑资料' : '上传资料'" width="520px" @closed="onClosed">
      <ElForm ref="formRef" :model="form" :rules="rules" label-width="80px">
        <ElFormItem v-if="!form.id" label="文件" prop="file">
          <ElUpload
            :show-file-list="false"
            :accept="ACCEPT"
            :auto-upload="false"
            :on-change="(f: UploadFile) => pickFile(f.raw!)"
          >
            <ElButton>选择文件</ElButton>
          </ElUpload>
          <span v-if="form.file" class="ml-3 text-sm truncate max-w-[260px]" :title="form.file.name">
            {{ form.file.name }}（{{ formatSize(form.file.size) }}）
          </span>
        </ElFormItem>
        <ElFormItem label="显示名" prop="name">
          <ElInput v-model="form.name" maxlength="100" placeholder="官网显示的名字，也是下载后的文件名" />
        </ElFormItem>
        <ElFormItem v-if="form.id" label="排序" prop="sort">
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
  import { ElMessage, type FormInstance, type FormRules, type UploadFile } from 'element-plus'
  import { addDownload, listDownload, replaceDownload, updateDownload } from '@/api/download'
  import { confirmDanger } from '@/utils/confirm'
  import type { DownloadFile } from '@/types/model/download'

  defineOptions({ name: 'Download' })

  const ACCEPT = '.xlsx,.xls,.pdf'
  const MAX_MB = 10

  const ext = (name: string) => name.slice(name.lastIndexOf('.') + 1).toLowerCase()
  const formatSize = (bytes: number) =>
    bytes >= 1024 * 1024 ? `${(bytes / 1024 / 1024).toFixed(1)} MB` : `${Math.max(1, Math.round(bytes / 1024))} KB`

  /** 类型、大小不对时提示并返回 false */
  const checkFile = (file: File) => {
    if (!['xlsx', 'xls', 'pdf'].includes(ext(file.name))) {
      ElMessage.error('只能上传 xlsx、xls、pdf 文件')
      return false
    }
    if (file.size > MAX_MB * 1024 * 1024) {
      ElMessage.error(`文件不能超过 ${MAX_MB}MB`)
      return false
    }
    return true
  }

  const loading = ref(false)
  const list = ref<DownloadFile[]>([])

  const load = async () => {
    loading.value = true
    try {
      list.value = (await listDownload()).data
    } finally {
      loading.value = false
    }
  }
  onMounted(load)

  // 启用、停用：立即生效
  const switching = ref<number>()
  const toggle = async (row: DownloadFile) => {
    switching.value = row.id
    try {
      await updateDownload(row.id, { name: row.name, enabled: !row.enabled, sort: row.sort })
      row.enabled = !row.enabled
      ElMessage.success(row.enabled ? '已启用，官网显示下载入口' : '已停用，官网不再显示')
    } finally {
      switching.value = undefined
    }
  }

  // 替换文件：官网下载地址不变，替换后立即下载到新文件
  const replacing = ref<number>()
  const beforeReplace = async (row: DownloadFile, file: File) =>
    checkFile(file) &&
    confirmDanger(`确定用「${file.name}」替换「${row.name}」吗？官网会立即下载新文件。`, '替换文件', '替换')
  const replace = async (row: DownloadFile, file: File) => {
    replacing.value = row.id
    try {
      await replaceDownload(row.id, file)
      ElMessage.success('已替换')
      load()
    } finally {
      replacing.value = undefined
    }
  }

  // 上传、编辑
  const dialogVisible = ref(false)
  const saving = ref(false)
  const formRef = ref<FormInstance>()
  type Form = { id?: number; name: string; sort: number; enabled: boolean; file: File | null }
  const form = reactive<Form>({ name: '', sort: 0, enabled: true, file: null })

  const rules: FormRules = {
    file: [{ validator: (_r, _v, cb) => (form.file ? cb() : cb(new Error('请选择文件'))), trigger: 'change' }],
    name: [{ required: true, message: '请输入显示名', trigger: 'blur' }]
  }

  const openDialog = (row?: DownloadFile) => {
    Object.assign(form, { id: undefined, name: '', sort: 0, enabled: true, file: null }, row ?? {})
    dialogVisible.value = true
  }
  const onClosed = () => {
    form.file = null
    formRef.value?.clearValidate()
  }

  const pickFile = (file: File) => {
    if (!checkFile(file)) return
    form.file = file
    // 没填显示名时用文件名（去掉扩展名）
    if (!form.name.trim()) form.name = file.name.replace(/\.[^.]+$/, '')
    formRef.value?.validateField('file')
  }

  const submit = async () => {
    if (!(await formRef.value?.validate().catch(() => false))) return
    saving.value = true
    try {
      if (form.id) {
        await updateDownload(form.id, { name: form.name.trim(), enabled: form.enabled, sort: form.sort })
      } else {
        await addDownload(form.name.trim(), form.file!)
      }
      ElMessage.success('保存成功')
      dialogVisible.value = false
      load()
    } finally {
      saving.value = false
    }
  }
</script>
