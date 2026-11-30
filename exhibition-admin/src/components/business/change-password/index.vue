<!-- 修改密码：成功后所有设备（包括本机）的登录都失效，回登录页重新登录 -->
<template>
  <ElDialog v-model="visible" title="修改密码" width="440px" append-to-body @closed="reset">
    <ElForm ref="formRef" :model="form" :rules="rules" label-width="90px" @submit.prevent>
      <ElFormItem label="旧密码" prop="oldPassword">
        <ElInput v-model="form.oldPassword" type="password" show-password autocomplete="current-password" />
      </ElFormItem>
      <ElFormItem label="新密码" prop="newPassword">
        <ElInput
          v-model="form.newPassword"
          type="password"
          show-password
          autocomplete="new-password"
          placeholder="至少 8 位"
        />
      </ElFormItem>
      <ElFormItem label="确认新密码" prop="confirmPassword">
        <ElInput v-model="form.confirmPassword" type="password" show-password autocomplete="new-password" />
      </ElFormItem>
    </ElForm>
    <p class="text-xs text-g-500 pl-[90px]">修改后所有设备都需要用新密码重新登录。</p>
    <template #footer>
      <ElButton @click="visible = false">取消</ElButton>
      <ElButton type="primary" :loading="submitting" @click="submit">确认修改</ElButton>
    </template>
  </ElDialog>
</template>

<script setup lang="ts">
  import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
  import { changePassword } from '@/api/auth'
  import { useUserStore } from '@/store/modules/user'

  defineOptions({ name: 'ChangePassword' })

  const visible = defineModel<boolean>({ required: true })

  const formRef = ref<FormInstance>()
  const submitting = ref(false)
  const form = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })

  const rules: FormRules = {
    oldPassword: [{ required: true, message: '请输入旧密码', trigger: 'blur' }],
    newPassword: [
      { required: true, message: '请输入新密码', trigger: 'blur' },
      { min: 8, message: '新密码至少 8 位', trigger: 'blur' },
      {
        validator: (_rule, value, callback) =>
          callback(value && value === form.oldPassword ? new Error('新密码不能与旧密码相同') : undefined),
        trigger: 'blur'
      }
    ],
    confirmPassword: [
      { required: true, message: '请再次输入新密码', trigger: 'blur' },
      {
        validator: (_rule, value, callback) =>
          callback(value !== form.newPassword ? new Error('两次输入的新密码不一致') : undefined),
        trigger: 'blur'
      }
    ]
  }

  const reset = () => {
    formRef.value?.resetFields()
  }

  const submit = async () => {
    if (!(await formRef.value?.validate().catch(() => false))) return
    submitting.value = true
    try {
      await changePassword({ oldPassword: form.oldPassword, newPassword: form.newPassword })
      visible.value = false
      ElMessage.success('密码已修改，请重新登录')
      useUserStore().logOut()
    } finally {
      submitting.value = false
    }
  }
</script>
