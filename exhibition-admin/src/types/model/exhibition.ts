/** 展会类型枚举 */
export enum ExhibitionType {
  ENERGY = 'ENERGY',
  ELEVATOR = 'ELEVATOR',
  MEDICAL = 'MEDICAL'
}

/** 展会类型显示映射 */
export const ExhibitionTypeMap = {
  [ExhibitionType.ENERGY]: '能源展',
  [ExhibitionType.ELEVATOR]: '电梯展',
  [ExhibitionType.MEDICAL]: '医疗展'
}

/** 展会对象 */
export interface Exhibition {
  /** 展会ID */
  id: number
  /** 展会名称 */
  name: string
  /** 展会内容 */
  content: string
  /** 开始日期 YYYY-MM-DD */
  startDate: string
  /** 结束日期 YYYY-MM-DD，不早于开始日期 */
  endDate: string
  /** 创建时间（后端填写） */
  createTime?: string
  /** 国家ID */
  country: number
  /** 国家名称 */
  countryName: string
  /** 地址 */
  location: string
  /** 排序 */
  sort: number
  /** 展会类型 */
  exhibitionType: ExhibitionType
  /** 主推：未结束的在官网列表里排最前 */
  featured: boolean
  /** 封面图（上传接口返回的相对路径），可不填 */
  coverUrl: string | null
  /** 展会 Logo（上传接口返回的相对路径），显示在官网展会列表左侧，可不填（#73） */
  logoUrl: string | null
  /** 一句话介绍，可不填 */
  summary: string | null
  /** 主办单位，可不填 */
  organizer: string | null
  /** 举办周期，如「每年一届」，可不填 */
  cycle: string | null
  /** 展会图片（上传接口返回的相对路径），按显示顺序；旧展会为 null */
  gallery: string[] | null
}

/** 展会查询参数 */
export interface ExhibitionQuery {
  /** 页码 */
  pageNum: number
  /** 每页条数 */
  pageSize: number
  /** 展会名称 */
  name?: string
  /** 国家ID */
  country?: number
  /** 展会类型（后端参数名为 type） */
  type?: ExhibitionType
  /** 只看未结束的 */
  upcoming?: boolean
}

/** 区域对象 */
export interface GlobalArea {
  /** ID */
  id: number
  /** 大洲编码 */
  continentCode: string
  /** 大洲名称 */
  continentName: string
  /** 国家编码 */
  countryCode: string
  /** 国家名称 */
  countryName: string
} 