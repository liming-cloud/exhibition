<script setup lang="ts">
import {reactive, ref} from 'vue'
import {useRouter} from 'vue-router'
import {ElMessage, ElMessageBox, type FormInstance, type FormRules} from 'element-plus'
import {ArrowDown, Expand, Fold, Key, SwitchButton} from '@element-plus/icons-vue'
import {clearToken} from '@/utils/auth'
import {changePassword} from '@/api/auth'

const router = useRouter()
const isCollapse = ref(false)

const handleCommand = (command: string) => {
  if (command === 'password') {
    openPassword()
  } else {
    handleLogout()
  }
}

// 修改密码：成功后所有设备（包括本机）的登录都失效，回登录页重新登录
const passwordOpen = ref(false)
const passwordSubmitting = ref(false)
const passwordRef = ref<FormInstance>()
const passwordForm = reactive({oldPassword: '', newPassword: '', confirmPassword: ''})
const passwordRules = reactive<FormRules>({
  oldPassword: [{required: true, message: '请输入旧密码', trigger: 'blur'}],
  newPassword: [
    {required: true, message: '请输入新密码', trigger: 'blur'},
    {min: 8, message: '新密码至少 8 位', trigger: 'blur'},
    {
      validator: (_rule, value, callback) =>
        callback(value && value === passwordForm.oldPassword ? new Error('新密码不能与旧密码相同') : undefined),
      trigger: 'blur'
    }
  ],
  confirmPassword: [
    {required: true, message: '请再次输入新密码', trigger: 'blur'},
    {
      validator: (_rule, value, callback) =>
        callback(value !== passwordForm.newPassword ? new Error('两次输入的新密码不一致') : undefined),
      trigger: 'blur'
    }
  ]
})

const openPassword = () => {
  passwordRef.value?.resetFields()
  Object.assign(passwordForm, {oldPassword: '', newPassword: '', confirmPassword: ''})
  passwordOpen.value = true
}

const submitPassword = () => {
  passwordRef.value?.validate(async valid => {
    if (!valid) return
    passwordSubmitting.value = true
    try {
      await changePassword({oldPassword: passwordForm.oldPassword, newPassword: passwordForm.newPassword})
      passwordOpen.value = false
      clearToken()
      ElMessage.success('密码已修改，请重新登录')
      router.push('/login')
    } finally {
      passwordSubmitting.value = false
    }
  })
}

const handleLogout = () => {
  ElMessageBox.confirm('确认退出登录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    clearToken()
    router.push('/login')
  })
}

const menuItems = [
  {
    icon: 'Picture',
    title: '轮播图管理',
    path: '/admin/carousel'
  },
  {
    icon: 'Document',
    title: '市场资讯管理',
    path: '/admin/news'
  },
  {
    icon: 'Discount',
    title: '补贴信息管理',
    path: '/admin/policy'
  },
  {
    icon: 'Calendar',
    title: '展会管理',
    path: '/admin/exhibition'
  },
  {
    icon: 'Collection',
    title: '案例管理',
    path: '/admin/cases'
  },
  {
    icon: 'UserFilled',
    title: '报名管理',
    path: '/admin/registration'
  },
  {
    icon: 'Phone',
    title: '联系信息管理',
    path: '/admin/contact'
  },
  {
    icon: 'Avatar',
    title: '顾问管理',
    path: '/admin/consultant'
  }
]
</script>

<template>
  <el-container class="layout-container">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="aside-container">
      <el-menu :collapse="isCollapse" router :default-active="$route.path" class="menu-container"
        :collapse-transition="false" background-color="#001529" text-color="#fff" active-text-color="#409EFF">
        <div class="logo-container">
          <!-- <img src="@/assets/logo.png" alt="Logo" class="logo-image" v-if="!isCollapse"> -->
          <span v-if="!isCollapse" class="logo-text">展会管理系统</span>
        </div>
        <el-menu-item v-for="item in menuItems" :key="item.path" :index="item.path" class="menu-item">
          <el-icon>
            <component :is="item.icon" />
          </el-icon>
          <template #title>{{ item.title }}</template>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header-container">
        <div class="header-left">
          <el-icon class="collapse-icon" @click="isCollapse = !isCollapse">
            <Fold v-if="!isCollapse" />
            <Expand v-else />
          </el-icon>
          <el-breadcrumb separator="/" class="breadcrumb">
            <el-breadcrumb-item :to="{ path: '/admin' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown @command="handleCommand" class="user-dropdown">
            <span class="user-info">
              <el-avatar :size="32" icon="User" class="user-avatar" />
              <span class="username">admin</span>
              <el-icon class="el-icon--right"><arrow-down /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="password">
                  <el-icon><key /></el-icon>
                  修改密码
                </el-dropdown-item>
                <el-dropdown-item command="logout">
                  <el-icon><switch-button /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-dialog title="修改密码" v-model="passwordOpen" width="460px" append-to-body>
            <el-form ref="passwordRef" :model="passwordForm" :rules="passwordRules" label-width="100px">
              <el-form-item label="旧密码" prop="oldPassword">
                <el-input v-model="passwordForm.oldPassword" type="password" show-password autocomplete="current-password" />
              </el-form-item>
              <el-form-item label="新密码" prop="newPassword">
                <el-input v-model="passwordForm.newPassword" type="password" show-password autocomplete="new-password"
                  placeholder="至少 8 位" />
              </el-form-item>
              <el-form-item label="确认新密码" prop="confirmPassword">
                <el-input v-model="passwordForm.confirmPassword" type="password" show-password autocomplete="new-password" />
              </el-form-item>
            </el-form>
            <p class="password-tip">修改后所有设备（包括本机）都需要用新密码重新登录。</p>
            <template #footer>
              <el-button type="primary" :loading="passwordSubmitting" @click="submitPassword">确 定</el-button>
              <el-button @click="passwordOpen = false">取 消</el-button>
            </template>
          </el-dialog>
        </div>
      </el-header>

      <el-main class="main-container">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout-container {
  height: 100vh;
}

.aside-container {
  transition: width 0.3s;
  overflow: hidden;
  background-color: #001529;
}

.menu-container {
  height: 100vh;
  border-right: none;
}

.logo-container {
  height: 64px;
  line-height: 64px;
  padding: 0 20px;
  display: flex;
  align-items: center;
  overflow: hidden;
  background-color: #002140;
}

.logo-image {
  height: 32px;
  margin-right: 12px;
}

.logo-text {
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
}

.menu-item {
  display: flex;
  align-items: center;
}

.header-container {
  background-color: #fff;
  border-bottom: 1px solid var(--border-color);
  box-shadow: 0 1px 4px var(--shadow-color);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  height: 64px;
}

.header-left {
  display: flex;
  align-items: center;
}

.collapse-icon {
  font-size: 20px;
  cursor: pointer;
  margin-right: 20px;
  color: var(--text-color);
}

.breadcrumb {
  margin-left: 16px;
}

.user-dropdown {
  cursor: pointer;
}

.user-info {
  display: flex;
  align-items: center;
}

.user-avatar {
  background-color: var(--primary-color);
  margin-right: 8px;
}

.username {
  font-size: 14px;
  margin: 0 8px;
  color: var(--text-color);
}

.password-tip {
  margin: 0 0 0 100px;
  font-size: 12px;
  color: var(--el-text-color-secondary);
}

.main-container {
  background-color: var(--container-background-color);
  padding: 20px;
  overflow-y: auto;
}

/* 页面切换动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>