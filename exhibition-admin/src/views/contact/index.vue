<!-- 联系信息：官网页脚、联系我们、关于我们显示的公司信息 -->
<template>
  <div class="contact-page">
    <ElCard v-loading="loading" shadow="never">
      <template #header>
        <div class="flex-cb">
          <div>
            <span class="font-medium">公司联系信息</span>
            <span class="list-tip">显示在官网页脚、「联系我们」和「关于我们」</span>
          </div>
          <ElTag v-if="dirty" type="warning" size="small" effect="plain">未保存</ElTag>
        </div>
      </template>
      <ElForm ref="formRef" :model="form" :rules="rules" label-width="100px" class="max-w-[860px]">
        <ElFormItem label="公司简介" prop="companyProfile">
          <ElInput
            v-model="form.companyProfile"
            type="textarea"
            :autosize="{ minRows: 4, maxRows: 10 }"
            maxlength="2000"
            show-word-limit
            placeholder="分段请直接换行"
          />
        </ElFormItem>
        <ElFormItem label="公司地址" prop="address">
          <ElInput v-model="form.address" maxlength="500" />
        </ElFormItem>
        <ElFormItem
          v-for="(_, index) in form.phone"
          :key="index"
          :label="index === 0 ? '联系电话' : ''"
          :prop="`phone.${index}`"
          :rules="phoneRule"
        >
          <div class="flex w-full gap-2">
            <ElInput v-model="form.phone[index]" maxlength="50" placeholder="如 010-53630591 或手机号" />
            <ElButton v-if="form.phone.length > 1" text type="danger" @click="form.phone.splice(index, 1)">删除</ElButton>
          </div>
        </ElFormItem>
        <ElFormItem :label="form.phone.length ? '' : '联系电话'">
          <ElButton text type="primary" @click="form.phone.push('')">
            <ArtSvgIcon icon="ri:add-line" class="mr-1" />添加电话
          </ElButton>
        </ElFormItem>
        <ElRow :gutter="24">
          <ElCol :xs="24" :md="12">
            <ElFormItem label="联系人" prop="contactPerson">
              <ElInput v-model="form.contactPerson" maxlength="100" />
            </ElFormItem>
          </ElCol>
          <ElCol :xs="24" :md="12">
            <ElFormItem label="邮箱" prop="email">
              <ElInput v-model="form.email" maxlength="100" />
            </ElFormItem>
          </ElCol>
          <ElCol :xs="24" :md="12">
            <ElFormItem label="工作时间" prop="workingHours">
              <ElInput v-model="form.workingHours" maxlength="100" placeholder="如：周一至周五 9:00-18:00" />
            </ElFormItem>
          </ElCol>
          <ElCol :xs="24" :md="12">
            <ElFormItem label="节假日安排" prop="holidayArrangement">
              <ElInput v-model="form.holidayArrangement" maxlength="100" />
            </ElFormItem>
          </ElCol>
        </ElRow>
        <ElFormItem label="微信二维码">
          <ImageUpload
            v-model="form.wechatQrcode"
            accept="image/png,image/jpeg"
            :max-mb="1"
            width="140px"
            height="140px"
            tip="显示在官网页脚、手机底部「加微信」和联系我们页；png 或 jpg，1MB 以内。不上传或移除后显示默认二维码"
          />
        </ElFormItem>
        <ElFormItem>
          <ElButton type="primary" :loading="saving" @click="save">保存</ElButton>
          <ElButton :disabled="!dirty" @click="reset">撤销修改</ElButton>
        </ElFormItem>
      </ElForm>
    </ElCard>
  </div>
</template>

<script setup lang="ts">
  import { ElMessage, ElMessageBox, type FormInstance, type FormItemRule, type FormRules } from 'element-plus'
  import { getContactInfo, updateContactInfo, type ContactInfo } from '@/api/contact'
  import ImageUpload from '@/components/business/image-upload/index.vue'

  defineOptions({ name: 'Contact' })

  type ContactForm = Omit<ContactInfo, 'id' | 'createTime' | 'updateTime'>
  const emptyForm = (): ContactForm => ({
    address: '',
    phone: [''],
    contactPerson: '',
    workingHours: '',
    holidayArrangement: '',
    email: '',
    companyProfile: '',
    wechatQrcode: null
  })

  const formRef = ref<FormInstance>()
  const form = reactive<ContactForm>(emptyForm())
  const loading = ref(false)
  const saving = ref(false)
  const saved = ref('')
  const dirty = computed(() => saved.value !== '' && saved.value !== JSON.stringify(form))

  const required = (message: string): FormItemRule[] => [{ required: true, message, trigger: 'blur' }]
  const rules: FormRules = {
    companyProfile: required('请输入公司简介'),
    address: required('请输入公司地址'),
    contactPerson: required('请输入联系人'),
    workingHours: required('请输入工作时间'),
    holidayArrangement: required('请输入节假日安排'),
    email: [...required('请输入邮箱'), { type: 'email', message: '邮箱格式不正确', trigger: 'blur' }]
  }
  const phoneRule: FormItemRule[] = [{ required: true, message: '请输入联系电话，不用可删除', trigger: 'blur' }]

  const apply = (data: Partial<ContactForm>) => {
    Object.assign(form, emptyForm(), data)
    if (!form.phone?.length) form.phone = ['']
    saved.value = JSON.stringify(form)
  }

  const load = async () => {
    loading.value = true
    try {
      const res = await getContactInfo()
      apply(res.data ?? {})
    } finally {
      loading.value = false
    }
  }
  onMounted(load)

  const reset = () => {
    apply(JSON.parse(saved.value))
    formRef.value?.clearValidate()
  }

  const save = async () => {
    if (!(await formRef.value?.validate().catch(() => false))) return
    saving.value = true
    try {
      const data = { ...form, phone: form.phone.map((p) => p.trim()).filter(Boolean) }
      await updateContactInfo(data)
      apply(data)
      ElMessage.success('保存成功，官网已更新')
    } finally {
      saving.value = false
    }
  }

  onBeforeRouteLeave(() =>
    dirty.value
      ? ElMessageBox.confirm('联系信息有未保存的修改，确定离开吗？', '提示', {
          type: 'warning',
          confirmButtonText: '离开',
          cancelButtonText: '继续编辑'
        })
          .then(() => true)
          .catch(() => false)
      : true
  )
</script>
