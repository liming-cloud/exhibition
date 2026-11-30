<!-- 图文编辑页（市场资讯、案例共用）：标题、封面、正文 -->
<template>
  <EditPage :title="title" :loading="loading" :saving="saving" :dirty="dirty" @back="backToList" @save="save">
    <ElForm ref="formRef" :model="form" :rules="rules" label-width="80px">
      <ElFormItem label="标题" prop="title">
        <ElInput v-model="form.title" maxlength="255" show-word-limit placeholder="请输入标题" />
      </ElFormItem>
      <ElFormItem label="封面图" prop="coverUrl">
        <ImageUpload v-model="form.coverUrl" :removable="false" tip="必填，显示在官网列表；建议横图 16:9，超过 1920px 会自动缩小" />
      </ElFormItem>
      <ElFormItem label="正文" prop="content">
        <ArtWangEditor v-model="form.content" class="w-full" />
      </ElFormItem>
    </ElForm>
  </EditPage>
</template>

<script setup lang="ts">
  import type { FormRules } from 'element-plus'
  import type { ApiResponse } from '@/types/model/common'
  import { useEditPage } from '@/hooks/business/useEditPage'
  import { isBlankHtml } from '@/utils/richText'
  import EditPage from '@/components/business/edit-page/index.vue'
  import ImageUpload from '@/components/business/image-upload/index.vue'

  defineOptions({ name: 'ArticleEdit' })

  interface ArticleForm {
    title: string
    coverUrl: string
    content: string
  }

  const props = defineProps<{
    label: string
    listPath: string
    load: (id: number) => Promise<ApiResponse<any>>
    add: (data: ArticleForm) => Promise<unknown>
    update: (id: number, data: ArticleForm) => Promise<unknown>
  }>()

  const form = reactive<ArticleForm>({ title: '', coverUrl: '', content: '' })

  const rules: FormRules = {
    title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
    coverUrl: [{ required: true, message: '请上传封面图', trigger: 'change' }],
    content: [
      {
        validator: (_r, value: string, cb) => cb(isBlankHtml(value) ? new Error('请填写正文') : undefined),
        trigger: 'change'
      }
    ]
  }

  const { title, formRef, loading, saving, dirty, save, backToList } = useEditPage({
    listPath: props.listPath,
    label: props.label,
    form,
    load: props.load,
    add: props.add,
    update: props.update,
    toSubmit: (f) => ({ title: f.title.trim(), coverUrl: f.coverUrl, content: f.content })
  })
</script>
