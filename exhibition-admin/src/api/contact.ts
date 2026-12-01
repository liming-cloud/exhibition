import request from '@/utils/request'
import type { ApiResponse } from '@/types/model/common'

// 联系信息接口类型定义
export interface ContactInfo {
    id?: number
    address: string
    phone: string[]
    contactPerson: string
    workingHours: string
    holidayArrangement: string
    email: string
    companyProfile: string
    /** 微信二维码（上传接口返回的相对路径），为空时官网显示默认二维码 */
    wechatQrcode: string | null
    createTime?: string
    updateTime?: string
}

// 获取联系信息
export function getContactInfo() {
    return request<ApiResponse<ContactInfo>>({
        url: '/contact/info',
        method: 'get'
    })
}

// 更新联系信息
export function updateContactInfo(data: Omit<ContactInfo, 'id' | 'createTime' | 'updateTime'>) {
    return request<ApiResponse<void>>({
        url: '/contact/update',
        method: 'put',
        data
    })
} 