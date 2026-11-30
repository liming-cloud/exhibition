<!-- 新增 / 编辑展会 -->
<template>
  <EditPage :title="title" :loading="loading" :saving="saving" :dirty="dirty" @back="backToList" @save="save">
    <ElForm ref="formRef" :model="form" :rules="rules" label-width="96px" label-position="right">
      <ElRow :gutter="24">
        <ElCol :span="24">
          <ElFormItem label="展会名称" prop="name">
            <ElInput v-model="form.name" maxlength="200" show-word-limit placeholder="如：德国慕尼黑国际太阳能技术博览会 Intersolar Europe" />
          </ElFormItem>
        </ElCol>
        <ElCol :xs="24" :lg="12">
          <ElFormItem label="展会类型" prop="exhibitionType">
            <ElRadioGroup v-model="form.exhibitionType">
              <ElRadioButton v-for="(label, value) in ExhibitionTypeMap" :key="value" :value="value">{{ label }}</ElRadioButton>
            </ElRadioGroup>
          </ElFormItem>
        </ElCol>
        <ElCol :xs="24" :lg="12">
          <ElFormItem label="展会日期" prop="startDate">
            <ElDatePicker
              v-model="dateRange"
              type="daterange"
              start-placeholder="开始日期"
              end-placeholder="结束日期"
              range-separator="至"
              value-format="YYYY-MM-DD"
              class="!w-full"
            />
          </ElFormItem>
        </ElCol>
        <ElCol :xs="24" :lg="12">
          <ElFormItem label="国家" prop="country">
            <CountrySelect v-model="form.country" class="w-full" />
          </ElFormItem>
        </ElCol>
        <ElCol :xs="24" :lg="12">
          <ElFormItem label="举办地址" prop="location">
            <ElInput v-model="form.location" maxlength="200" placeholder="城市 / 场馆，如：慕尼黑国际展览中心" />
          </ElFormItem>
        </ElCol>
        <ElCol :span="24">
          <ElFormItem label="一句话介绍" prop="summary">
            <ElInput v-model="form.summary" maxlength="200" show-word-limit placeholder="选填，显示在官网展会详情标题下方" />
          </ElFormItem>
        </ElCol>
        <ElCol :xs="24" :lg="12">
          <ElFormItem label="封面图" prop="coverUrl">
            <ImageUpload v-model="form.coverUrl" tip="选填，显示在官网展会详情页顶部；建议横图 16:9" />
          </ElFormItem>
        </ElCol>
        <ElCol :xs="24" :lg="12">
          <ElFormItem label="主推" prop="featured">
            <div>
              <ElSwitch v-model="form.featured" />
              <p class="form-tip">未结束的主推展会在官网首页和展会列表里排最前</p>
            </div>
          </ElFormItem>
          <ElFormItem label="排序" prop="sort">
            <div>
              <ElInputNumber v-model="form.sort" :min="0" :max="999" controls-position="right" />
              <p class="form-tip">数字小的在前</p>
            </div>
          </ElFormItem>
        </ElCol>
        <ElCol :span="24">
          <ElFormItem label="展会内容" prop="content">
            <ArtWangEditor v-model="form.content" class="w-full" />
          </ElFormItem>
        </ElCol>
      </ElRow>
    </ElForm>
  </EditPage>
</template>

<script setup lang="ts">
  import type { FormRules } from 'element-plus'
  import { addExhibition, getExhibition, updateExhibition, type ExhibitionForm } from '@/api/exhibition'
  import { type Exhibition, ExhibitionType, ExhibitionTypeMap } from '@/types/model/exhibition'
  import { useEditPage } from '@/hooks/business/useEditPage'
  import { isBlankHtml } from '@/utils/richText'
  import EditPage from '@/components/business/edit-page/index.vue'
  import CountrySelect from '@/components/business/country-select/index.vue'
  import ImageUpload from '@/components/business/image-upload/index.vue'

  defineOptions({ name: 'ExhibitionEdit' })

  const form = reactive<Omit<Exhibition, 'id' | 'countryName' | 'country'> & { country?: number }>({
    name: '',
    exhibitionType: ExhibitionType.ENERGY,
    content: '',
    location: '',
    startDate: '',
    endDate: '',
    country: undefined,
    sort: 0,
    featured: false,
    coverUrl: null,
    summary: null
  })

  /** 日期范围选择器与 startDate / endDate 双向绑定；单日展会开始、结束选同一天 */
  const dateRange = computed({
    get: () => (form.startDate ? [form.startDate, form.endDate] : []),
    set: (val: string[] | null) => {
      form.startDate = val?.[0] ?? ''
      form.endDate = val?.[1] ?? ''
    }
  })

  const rules: FormRules = {
    name: [{ required: true, message: '请输入展会名称', trigger: 'blur' }],
    exhibitionType: [{ required: true, message: '请选择展会类型', trigger: 'change' }],
    startDate: [{ required: true, message: '请选择展会日期', trigger: 'change' }],
    country: [{ required: true, message: '请选择国家', trigger: 'change' }],
    location: [{ required: true, message: '请输入举办地址', trigger: 'blur' }],
    content: [
      {
        validator: (_r, value: string, cb) => cb(isBlankHtml(value) ? new Error('请填写展会内容') : undefined),
        trigger: 'change'
      }
    ]
  }

  const { title, formRef, loading, saving, dirty, save, backToList } = useEditPage({
    listPath: '/exhibition/list',
    label: '展会',
    form,
    load: getExhibition,
    add: addExhibition,
    update: updateExhibition,
    toSubmit: (f): ExhibitionForm => ({
      name: f.name.trim(),
      exhibitionType: f.exhibitionType,
      content: f.content,
      location: f.location.trim(),
      startDate: f.startDate,
      endDate: f.endDate,
      country: f.country!,
      sort: f.sort,
      featured: f.featured,
      coverUrl: f.coverUrl,
      summary: f.summary?.trim() || null
    })
  })
</script>
