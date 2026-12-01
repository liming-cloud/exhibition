/** 顾问联系人（官网联系我们、关于我们、展会详情展示） */
export interface Consultant {
  id?: number
  /** 姓名 */
  name: string
  /** 负责区域，如「欧洲展会顾问」 */
  title: string
  /** 电话 */
  phone: string
  /** 微信号，可不填 */
  wechat: string | null
  /** 负责大洲编码（如 EU），展会详情按展会所在大洲匹配；为空或 null 是通用顾问 */
  continents: string[] | null
  /** 排序，小的在前 */
  sort: number
  createTime?: string
  updateTime?: string
}
