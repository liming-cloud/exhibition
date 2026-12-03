import type { CountryStat, Exhibition, ExhibitionQuery, RegistrationSubmit } from '~/types/exhibition'
import type { ApiResponse, TableDataInfo } from '~/types/common'
import type { Consultant } from '~/types/contact'

export const useExhibitionApi = () => {
  return {
    /**
     * 获取展会列表（不含正文），筛选、排序、分页都在后端
     */
    getList: async (params: ExhibitionQuery) => {
      return useHttp<TableDataInfo<Exhibition>>('/exhibition/page', {
        method: 'GET',
        params
      })
    },

    /**
     * 获取展会详情
     */
    getDetail: async (id: number) => {
      const res = await useHttp<ApiResponse<Exhibition>>(`/exhibition/detail/${id}`, {
        method: 'GET'
      }).catch(ignoreNotFound)
      return res?.data ?? null
    },

    /**
     * 展会负责顾问：展会所在大洲的顾问前 2 位，没有则取通用顾问；出错时返回空列表，页面隐藏顾问区
     */
    getConsultants: async (id: number) => {
      try {
        const res = await useHttp<ApiResponse<Consultant[]>>(`/exhibition/consultants/${id}`, {
          method: 'GET'
        })
        return res.data ?? []
      } catch {
        return []
      }
    },

    /**
     * 主推展会（首页重点及热门展会）：includeEnded 时含已结束的，未结束的在前；封面为空时后端已回退图集第一张
     */
    getFeatured: async (includeEnded = false) => {
      const res = await useHttp<ApiResponse<Exhibition[]>>('/exhibition/featured', {
        method: 'GET',
        params: { includeEnded }
      })
      return res.data ?? []
    },

    /**
     * 有展会的国家及展会数量
     */
    getCountries: async () => {
      const res = await useHttp<ApiResponse<CountryStat[]>>('/exhibition/countries', {
        method: 'GET'
      })
      return res.data ?? []
    },

    /**
     * 有展会的年份，升序
     */
    getYears: async () => {
      const res = await useHttp<ApiResponse<number[]>>('/exhibition/years', {
        method: 'GET'
      })
      return res.data ?? []
    },

    /**
     * 提交报名 / 咨询下一届，失败时抛出
     */
    submitRegistration: async (body: RegistrationSubmit) => {
      await useHttp('/exhibition/registration/submit', {
        method: 'POST',
        body
      })
    }
  }
}
