import type {AxiosInstance, AxiosRequestConfig, AxiosResponse} from 'axios'
import axios from 'axios'
import {ElMessage} from 'element-plus'
import router from '@/router'
import {clearToken, getToken} from '@/utils/auth'

/** 获取图片完整URL */
export function getImageUrl(path: string) {
  if (!path) return ''
  if (path.startsWith('http') || path.startsWith('https')) {
    return path
  }
  return `/api/file/preview?path=${encodeURIComponent(path)}`
}

// 创建axios实例
const service: AxiosInstance = axios.create({
  baseURL: '/api',
  timeout: 10000
})

// 请求拦截器
service.interceptors.request.use(
  (config) => {
    const token = getToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    // 对请求错误做些什么
    console.log(error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data

    // 如果返回的状态码不是200，说明接口有问题，把错误信息显示出来
    if (res.code !== 200) {
      ElMessage({
        message: res.msg || '系统出错',
        type: 'error',
        duration: 5 * 1000
      })

      return Promise.reject(new Error(res.msg || '系统出错'))
    } else {
      return res
    }
  },
  (error) => {
    console.log('err' + error)
    // 未登录或令牌过期（登录接口自身的 401 是账号密码错误，照常提示）：清除令牌，回登录页后再回到当前页面
    if (error.response?.status === 401 && error.config?.url !== '/auth/login') {
      clearToken()
      const current = router.currentRoute.value
      if (current.path !== '/login') {
        // 页面同时发出的多个请求都会 401，合并成一条提示
        ElMessage({message: '登录已过期，请重新登录', type: 'warning', grouping: true})
        router.push({path: '/login', query: {redirect: current.fullPath}})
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