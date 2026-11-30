import type { AxiosInstance, AxiosRequestConfig, AxiosResponse } from 'axios'
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken } from '@/utils/auth'
import { useUserStore } from '@/store/modules/user'

/** 获取图片完整URL：上传接口返回的相对路径走预览接口，完整地址（含原型的 data:/blob:）原样返回 */
export function getImageUrl(path?: string | null) {
  if (!path) return ''
  if (/^(https?:|data:|blob:)/.test(path)) {
    return path
  }
  // 原型的示例图片（mock/xxx.jpg）随页面一起发布
  if (import.meta.env.VITE_MOCK === '1') {
    return import.meta.env.BASE_URL + path
  }
  return `/api/file/preview?path=${encodeURIComponent(path)}`
}

// 创建axios实例
const service: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 原型模式：请求交给本地 mock 数据处理，不访问后端（正式构建里这个分支和 mock 数据都不会打包）
if (import.meta.env.VITE_MOCK === '1') {
  service.defaults.adapter = async (config) => (await import('@/mock')).mockAdapter(config)
}

// 请求拦截器
service.interceptors.request.use((config) => {
  const token = getToken()
  if (token) {
    config.headers.Authorization = `Bearer ${token}`
  }
  return config
})

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data

    // 如果返回的状态码不是200，说明接口有问题，把错误信息显示出来
    if (res.code !== 200) {
      ElMessage({ message: res.msg || '系统出错', type: 'error', duration: 5 * 1000 })
      return Promise.reject(new Error(res.msg || '系统出错'))
    }
    return res
  },
  (error) => {
    // 未登录或令牌过期（登录接口自身的 401 是账号密码错误，照常提示）：回登录页，登录后回到当前页面
    if (error.response?.status === 401 && error.config?.url !== '/auth/login') {
      const userStore = useUserStore()
      if (userStore.isLogin) {
        // 页面同时发出的多个请求都会 401，合并成一条提示
        ElMessage({ message: '登录已过期，请重新登录', type: 'warning', grouping: true })
        userStore.logOut()
      }
      return Promise.reject(error)
    }
    // 后端出错时也返回 { code, msg }，优先显示后端给出的原因
    ElMessage({
      message: error.response?.data?.msg || error.message,
      type: 'error',
      duration: 5 * 1000
    })
    return Promise.reject(error)
  }
)

const request = <T = any>(config: AxiosRequestConfig): Promise<T> => {
  return service(config) as unknown as Promise<T>
}

export default request
