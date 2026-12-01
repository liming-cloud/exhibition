/**
 * 联系信息接口
 */
export interface ContactInfo {
    /** 公司地址 */
    address: string
    /** 联系电话 */
    phone: string[]
    /** 联系人 */
    contactPerson: string
    /** 工作时间 */
    workingHours: string
    /** 节假日安排 */
    holidayArrangement: string
    /** 业务咨询邮箱 */
    email: string
    /** 公司简介 */
    companyProfile: string
    /** 微信二维码（后台上传的相对路径），为空时用默认二维码 */
    wechatQrcode?: string | null
} 
/**
 * 顾问联系人（GET /contact/consultants，后台「顾问管理」维护）
 */
export interface Consultant {
    id: number
    name: string
    /** 负责区域，如「欧洲展会顾问」 */
    title: string
    phone: string
    wechat?: string
    /** 负责大洲编码，空数组为通用顾问（#55） */
    continents?: string[] | null
    sort: number
}
