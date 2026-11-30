/**
 * 用户状态：登录状态、令牌、语言、搜索历史
 *
 * 令牌由后端签发、12 小时有效，存在 utils/auth（带过期时间）；
 * 后台只有一个管理员账号，用户信息不请求接口，登录后写入固定值。
 *
 * @module store/modules/user
 */
import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { LanguageEnum } from '@/enums/appEnum'
import { router } from '@/router'
import { useSettingStore } from './setting'
import { useWorktabStore } from './worktab'
import { AppRouteRecord } from '@/types/router'
import { setPageTitle } from '@/utils/router'
import { resetRouterState } from '@/router/guards/beforeEach'
import { useMenuStore } from './menu'
import { clearToken, getToken, setToken as saveToken } from '@/utils/auth'

/** 唯一的管理员；roles 用于模板的菜单过滤 */
const ADMIN_INFO: Api.Auth.UserInfo = {
  userId: 1,
  userName: 'admin',
  email: '',
  roles: ['R_SUPER'],
  buttons: []
}

export const useUserStore = defineStore(
  'userStore',
  () => {
    const language = ref(LanguageEnum.ZH)
    const loggedIn = ref(false)
    const info = ref<Partial<Api.Auth.UserInfo>>({})
    const searchHistory = ref<AppRouteRecord[]>([])

    /** 已登录且令牌未过期 */
    const isLogin = computed(() => loggedIn.value && !!getToken())
    const getUserInfo = computed(() => info.value)
    const getSettingState = computed(() => useSettingStore().$state)
    const getWorktabState = computed(() => useWorktabStore().$state)

    const setUserInfo = (newInfo: Api.Auth.UserInfo) => {
      info.value = newInfo
    }

    const setLanguage = (lang: LanguageEnum) => {
      setPageTitle(router.currentRoute.value)
      language.value = lang
    }

    const setSearchHistory = (list: AppRouteRecord[]) => {
      searchHistory.value = list
    }

    /** 登录成功：保存令牌 */
    const login = (token: string, expiresAt: number) => {
      saveToken(token, expiresAt)
      info.value = ADMIN_INFO
      loggedIn.value = true
    }

    /** 令牌过期后同步登录状态（localStorage 不是响应式的，路由守卫每次导航前调用） */
    const syncLogin = () => {
      if (loggedIn.value && !getToken()) loggedIn.value = false
    }

    /** 清除登录状态和动态路由，不跳转 */
    const clearSession = () => {
      clearToken()
      info.value = {}
      loggedIn.value = false
      sessionStorage.removeItem('iframeRoutes')
      useMenuStore().setHomePath('')
      resetRouterState(500)
    }

    /** 退出登录（含令牌过期、改密后）：清除登录状态，回登录页，登录后回到当前页面 */
    const logOut = () => {
      clearSession()
      const currentRoute = router.currentRoute.value
      const redirect = currentRoute.name !== 'Login' ? currentRoute.fullPath : undefined
      router.push({ name: 'Login', query: redirect ? { redirect } : undefined })
    }

    return {
      language,
      loggedIn,
      isLogin,
      info,
      searchHistory,
      getUserInfo,
      getSettingState,
      getWorktabState,
      setUserInfo,
      setLanguage,
      setSearchHistory,
      login,
      syncLogin,
      clearSession,
      logOut
    }
  },
  {
    persist: {
      key: 'user',
      storage: localStorage,
      pick: ['language', 'loggedIn', 'info', 'searchHistory']
    }
  }
)
