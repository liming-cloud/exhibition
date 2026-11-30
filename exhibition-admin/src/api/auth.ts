import request from '@/utils/request'
import type { ApiResponse } from '@/types/common'
import type { LoginForm } from '@/types'

export interface LoginResult {
    token: string
    /** 过期时间（毫秒时间戳） */
    expiresAt: number
}

// 后台登录
export function login(data: LoginForm) {
    return request<ApiResponse<LoginResult>>({
        url: '/auth/login',
        method: 'post',
        data
    })
}

// 修改密码：成功后所有已登录的令牌失效，需要重新登录
export function changePassword(data: { oldPassword: string, newPassword: string }) {
    return request<ApiResponse<void>>({
        url: '/auth/password',
        method: 'put',
        data
    })
}
