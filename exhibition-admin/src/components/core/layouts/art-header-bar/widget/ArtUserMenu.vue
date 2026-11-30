<!-- 用户菜单：修改密码、退出登录 -->
<template>
  <ElPopover
    ref="userMenuPopover"
    placement="bottom-end"
    :width="220"
    :hide-after="0"
    :offset="10"
    trigger="hover"
    :show-arrow="false"
    popper-class="user-menu-popover"
    popper-style="padding: 5px 16px;"
  >
    <template #reference>
      <div class="flex-c mr-5 c-p max-sm:mr-[16px]">
        <ElAvatar :size="32" class="avatar">{{ initial }}</ElAvatar>
        <span class="ml-2 text-sm text-g-700 max-sm:hidden">{{ userInfo.userName }}</span>
      </div>
    </template>
    <template #default>
      <div class="pt-3">
        <div class="flex-c pb-1 px-0">
          <ElAvatar :size="40" class="avatar mr-3">{{ initial }}</ElAvatar>
          <div class="min-w-0">
            <span class="block text-sm font-medium text-g-800 truncate">{{ userInfo.userName }}</span>
            <span class="block mt-0.5 text-xs text-g-500">管理员</span>
          </div>
        </div>
        <ul class="py-4 mt-3 border-t border-g-300/80">
          <li class="btn-item" @click="openPassword">
            <ArtSvgIcon icon="ri:lock-password-line" />
            <span>修改密码</span>
          </li>
          <div class="w-full h-px my-2 bg-g-300/80"></div>
          <div class="log-out c-p" @click="loginOut">退出登录</div>
        </ul>
      </div>
    </template>
  </ElPopover>
  <ChangePassword v-model="passwordVisible" />
</template>

<script setup lang="ts">
  import { ElMessageBox } from 'element-plus'
  import { useUserStore } from '@/store/modules/user'
  import ChangePassword from '@/components/business/change-password/index.vue'

  defineOptions({ name: 'ArtUserMenu' })

  const userStore = useUserStore()
  const { getUserInfo: userInfo } = storeToRefs(userStore)
  const initial = computed(() => (userInfo.value.userName || 'A').charAt(0).toUpperCase())
  const userMenuPopover = ref()
  const passwordVisible = ref(false)

  const closeUserMenu = () => {
    setTimeout(() => userMenuPopover.value?.hide(), 100)
  }

  const openPassword = () => {
    closeUserMenu()
    passwordVisible.value = true
  }

  const loginOut = () => {
    closeUserMenu()
    setTimeout(() => {
      ElMessageBox.confirm('确认退出登录吗？', '提示', {
        confirmButtonText: '退出',
        cancelButtonText: '取消',
        customClass: 'login-out-dialog'
      }).then(() => userStore.logOut())
    }, 200)
  }
</script>

<style scoped>
  @reference '@styles/core/tailwind.css';

  .avatar {
    color: #fff;
    background: var(--el-color-primary);
  }

  @layer components {
    .btn-item {
      @apply flex items-center p-2 mb-3 select-none rounded-md cursor-pointer last:mb-0;

      span {
        @apply text-sm;
      }

      .art-svg-icon {
        @apply mr-2 text-base;
      }

      &:hover {
        background-color: var(--art-gray-200);
      }
    }
  }

  .log-out {
    @apply py-1.5
    mt-5
    text-xs
    text-center
    border
    border-g-400
    rounded-md
    transition-all
    duration-200
    hover:shadow-xl;
  }
</style>
