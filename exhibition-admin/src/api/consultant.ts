import request from '@/utils/request'
import type {Consultant} from '@/types/model/consultant'
import type {ApiResponse} from '@/types/model/common'

/** 全部顾问，按排序升序 */
export function listConsultant() {
  return request<ApiResponse<Consultant[]>>({
    url: '/contact/consultants',
    method: 'get'
  })
}

/** 顾问表单字段（新增、修改只提交这些） */
export type ConsultantForm = Pick<Consultant, 'name' | 'title' | 'phone' | 'wechat' | 'continents' | 'sort'>

/** 新增顾问 */
export function addConsultant(data: ConsultantForm) {
  return request<ApiResponse<void>>({
    url: '/contact/consultants/add',
    method: 'post',
    data
  })
}

/** 修改顾问 */
export function updateConsultant(id: number, data: ConsultantForm) {
  return request<ApiResponse<void>>({
    url: `/contact/consultants/update/${id}`,
    method: 'put',
    data
  })
}

/** 删除顾问 */
export function delConsultant(id: number) {
  return request<ApiResponse<void>>({
    url: `/contact/consultants/delete/${id}`,
    method: 'delete'
  })
}
