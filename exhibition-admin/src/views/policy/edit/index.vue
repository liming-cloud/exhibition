<!-- 新增 / 编辑补贴政策 -->
<template>
  <EditPage :title="title" :loading="loading" :saving="saving" :dirty="dirty" @back="backToList" @save="save">
    <ElForm ref="formRef" :model="form" :rules="rules" label-width="96px">
      <ElFormItem label="标题" prop="title">
        <ElInput v-model="form.title" maxlength="255" show-word-limit placeholder="如：2027 年境外展会参展补贴申报通知" />
      </ElFormItem>
      <ElRow :gutter="24">
        <ElCol :xs="24" :lg="12">
          <ElFormItem label="补贴金额" prop="price">
            <ElInputNumber
              v-model="form.price"
              :min="0"
              :step="1000"
              :precision="0"
              controls-position="right"
              class="!w-[220px]"
            />
            <span class="ml-2 text-g-500">元（最高额度）</span>
          </ElFormItem>
        </ElCol>
        <ElCol :xs="24" :lg="12">
          <ElFormItem label="申报时间" prop="startTime">
            <ElDatePicker
              v-model="dateRange"
              type="daterange"
              start-placeholder="开始日期"
              end-placeholder="截止日期"
              range-separator="至"
              value-format="YYYY-MM-DD"
              class="!w-full"
            />
          </ElFormItem>
        </ElCol>
      </ElRow>
      <ElFormItem label="内容" prop="content">
        <ArtWangEditor v-model="form.content" class="w-full" />
      </ElFormItem>
    </ElForm>
  </EditPage>
</template>

<script setup lang="ts">
  import type { FormRules } from 'element-plus'
  import { addSubsidies, getSubsidies, updateSubsidies, type SubsidiesForm } from '@/api/subsidies'
  import { useEditPage } from '@/hooks/business/useEditPage'
  import { isBlankHtml } from '@/utils/richText'
  import EditPage from '@/components/business/edit-page/index.vue'

  defineOptions({ name: 'PolicyEdit' })

  const form = reactive<Omit<SubsidiesForm, 'price'> & { price?: number }>({
    title: '',
    content: '',
    price: undefined,
    startTime: '',
    endTime: ''
  })

  /** 按日期选择：开始当天 0 点到截止当天 23:59:59 */
  const dateRange = computed({
    get: () => (form.startTime ? [form.startTime.slice(0, 10), form.endTime.slice(0, 10)] : []),
    set: (val: string[] | null) => {
      form.startTime = val?.[0] ? `${val[0]} 00:00:00` : ''
      form.endTime = val?.[1] ? `${val[1]} 23:59:59` : ''
    }
  })

  const rules: FormRules = {
    title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
    price: [{ required: true, message: '请输入补贴金额', trigger: 'change' }],
    startTime: [{ required: true, message: '请选择申报时间', trigger: 'change' }],
    content: [
      {
        validator: (_r, value: string, cb) => cb(isBlankHtml(value) ? new Error('请填写内容') : undefined),
        trigger: 'change'
      }
    ]
  }

  const { title, formRef, loading, saving, dirty, save, backToList } = useEditPage({
    listPath: '/content/policy',
    label: '补贴',
    form,
    load: getSubsidies,
    add: addSubsidies,
    update: updateSubsidies,
    toSubmit: (f): SubsidiesForm => ({
      title: f.title.trim(),
      content: f.content,
      price: f.price!,
      startTime: f.startTime,
      endTime: f.endTime
    })
  })
</script>
