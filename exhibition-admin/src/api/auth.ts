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
