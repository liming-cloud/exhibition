<!-- 登录页 -->
<template>
  <div class="login-page">
    <section class="brand">
      <div class="brand-logo">
        <ArtLogo full :size="30" />
      </div>
      <div class="brand-text">
        <h1>出展服务管理后台</h1>
        <p>维护官网的展会、报名、资讯与顾问信息</p>
        <ul>
          <li><ArtSvgIcon icon="ri:calendar-event-line" />展会发布与报名跟进</li>
          <li><ArtSvgIcon icon="ri:article-line" />资讯、补贴政策与案例</li>
          <li><ArtSvgIcon icon="ri:customer-service-2-line" />顾问与联系方式</li>
        </ul>
      </div>
      <p class="brand-foot">© {{ year }} TOPEXPO</p>
    </section>

    <section class="panel">
      <div class="form-box">
        <ArtLogo class="mobile-logo" full :size="26" />
        <h2>欢迎登录</h2>
        <p class="sub">请输入管理员账号和密码</p>
        <ElForm
          ref="formRef"
          :model="form"
          :rules="rules"
          size="large"
          class="mt-8"
          @keyup.enter="handleSubmit"
          @submit.prevent
        >
          <ElFormItem prop="username">
            <ElInput v-model.trim="form.username" placeholder="用户名" autocomplete="username">
              <template #prefix><ArtSvgIcon icon="ri:user-3-line" /></template>
            </ElInput>
          </ElFormItem>
          <ElFormItem prop="password">
            <ElInput
              v-model="form.password"
              type="password"
              placeholder="密码"
              show-password
              autocomplete="current-password"
            >
              <template #prefix><ArtSvgIcon icon="ri:lock-line" /></template>
            </ElInput>
          </ElFormItem>
          <ElButton class="w-full mt-2" type="primary" size="large" :loading="loading" @click="handleSubmit">
            登录
          </ElButton>
        </ElForm>
        <p v-if="isMock" class="mock-tip">原型演示：任意用户名和密码都能登录，数据只保存在本页面。</p>
      </div>
    </section>
  </div>
</template>

<script setup lang="ts">
  import type { FormInstance, FormRules } from 'element-plus'
  import { ElMessage } from 'element-plus'
  import { login } from '@/api/auth'
  import { useUserStore } from '@/store/modules/user'

  defineOptions({ name: 'Login' })

  const route = useRoute()
  const router = useRouter()
  const userStore = useUserStore()

  const isMock = import.meta.env.VITE_MOCK === '1'
  const year = new Date().getFullYear()

  const formRef = ref<FormInstance>()
  const form = reactive({ username: isMock ? 'admin' : '', password: '' })
  const rules: FormRules = {
    username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
    password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
  }
  const loading = ref(false)

  const handleSubmit = async () => {
    if (!(await formRef.value?.validate().catch(() => false))) return
    loading.value = true
    try {
      // 账号错误、失败次数过多等原因由请求工具统一提示
      const res = await login(form)
      userStore.login(res.data.token, res.data.expiresAt)
      ElMessage.success('登录成功')
      const redirect = route.query.redirect as string | undefined
      router.push(redirect && redirect.startsWith('/') ? redirect : '/')
    } catch {
      // 已提示
    } finally {
      loading.value = false
    }
  }
</script>

<style scoped lang="scss">
  .login-page {
    display: flex;
    width: 100%;
    min-height: 100vh;
    background: var(--default-box-color);
  }

  .brand {
    position: relative;
    display: flex;
    flex-direction: column;
    justify-content: space-between;
    width: 44%;
    max-width: 640px;
    padding: 40px 56px;
    overflow: hidden;
    color: #fff;
    background:
      radial-gradient(circle at 85% 15%, rgb(238 135 68 / 35%), transparent 45%),
      radial-gradient(circle at 10% 90%, rgb(238 135 68 / 20%), transparent 40%),
      linear-gradient(155deg, #1f2470 0%, #2b2f8f 55%, #1a1e5c 100%);

    .brand-logo {
      display: inline-flex;
      align-self: flex-start;
      padding: 10px 16px;
      background: #fff;
      border-radius: 10px;
    }

    .brand-text {
      h1 {
        font-size: 34px;
        font-weight: 600;
        line-height: 1.3;
      }

      p {
        margin-top: 12px;
        font-size: 15px;
        opacity: 0.8;
      }

      ul {
        margin-top: 36px;

        li {
          display: flex;
          gap: 10px;
          align-items: center;
          margin-top: 14px;
          font-size: 15px;
          opacity: 0.92;

          .art-svg-icon {
            font-size: 20px;
            color: #f5b78e;
          }
        }
      }
    }

    .brand-foot {
      font-size: 13px;
      opacity: 0.6;
    }
  }

  .panel {
    display: flex;
    flex: 1;
    align-items: center;
    justify-content: center;
    padding: 40px 24px;
  }

  .form-box {
    width: 100%;
    max-width: 380px;

    .mobile-logo {
      display: none;
      margin-bottom: 28px;
    }

    h2 {
      font-size: 28px;
      font-weight: 600;
      color: var(--art-gray-900);
    }

    .sub {
      margin-top: 8px;
      font-size: 14px;
      color: var(--art-gray-600);
    }

    .mock-tip {
      padding: 10px 12px;
      margin-top: 20px;
      font-size: 13px;
      line-height: 1.6;
      color: #a34000;
      background: #fef6f0;
      border-radius: 8px;
    }
  }

  @media (width <= 900px) {
    .brand {
      display: none;
    }

    .form-box .mobile-logo {
      display: flex;
    }
  }
</style>
